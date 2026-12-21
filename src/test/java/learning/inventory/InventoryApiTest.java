package learning.inventory;

import java.math.BigDecimal;
import java.util.concurrent.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import learning.inventory.InventoryDtos.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests run actual Spring Data repositories against H2. We do not
 * wrap tests in one transaction, so commits/rollbacks and concurrent calls are real.
 */
@SpringBootTest
@AutoConfigureMockMvc
class InventoryApiTest {
    @Autowired MockMvc mvc;
    @Autowired ProductRepository products;
    @Autowired MovementRepository movements;
    @Autowired InventoryService service;

    @BeforeEach void clear() {
        // Delete dependent rows first to respect the foreign key.
        movements.deleteAll();
        products.deleteAll();
    }

    private String createProduct(String sku, int stock) throws Exception {
        return mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"" + sku + "\",\"name\":\"Notebook\",\"unitPrice\":21.50,\"initialStock\":" + stock + "}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.stock").value(stock))
                .andReturn().getResponse().getHeader("Location");
    }

    @Test void createFindAndNormalizeSku() throws Exception {
        String path = createProduct("note-1", 10);
        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("NOTE-1"));
        assertThat(products.findBySku("NOTE-1")).isPresent();
    }

    @Test void movementChangesStockAndWritesHistory() throws Exception {
        String path = createProduct("NOTE-2", 10);
        mvc.perform(post(path + "/movements").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"ISSUE\",\"quantity\":3,\"reason\":\"Order 12\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.stockAfter").value(7));
        mvc.perform(post(path + "/movements").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"RECEIVE\",\"quantity\":2,\"reason\":\"Delivery\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.stockAfter").value(9));
        mvc.perform(get(path)).andExpect(jsonPath("$.stock").value(9));
        mvc.perform(get(path + "/movements")).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("RECEIVE"));
    }

    @Test void rejectedIssueLeavesStockAndHistoryUnchanged() throws Exception {
        String path = createProduct("NOTE-3", 4);
        mvc.perform(post(path + "/movements").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"ISSUE\",\"quantity\":5,\"reason\":\"Too many\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONFLICT"));
        mvc.perform(get(path)).andExpect(jsonPath("$.stock").value(4));
        mvc.perform(get(path + "/movements")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test void duplicateSkuAndInvalidInputsAreRejected() throws Exception {
        createProduct("ABC-1", 3);
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"abc-1\",\"name\":\"Duplicate\",\"unitPrice\":1,\"initialStock\":1}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"?\",\"name\":\" \",\"unitPrice\":-1,\"initialStock\":-1}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.sku").exists());
        assertThat(products.count()).isEqualTo(1);
    }

    @Test void filterLowStockAndHandleMissingProduct() throws Exception {
        createProduct("LOW-1", 5);
        createProduct("HIGH-1", 6);
        mvc.perform(get("/api/products").param("lowStock", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].sku").value("LOW-1"));
        mvc.perform(get("/api/products").param("lowStock", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products/999999")).andExpect(status().isNotFound());
    }

    @Test void concurrentIssuesCannotOversell() throws Exception {
        var product = service.create(new CreateProduct("RACE-1", "Test", new BigDecimal("1.00"), 5));
        // Release both workers at once; each service method has its own transaction.
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        Callable<Boolean> issue = () -> {
            start.await();
            try {
                service.adjust(product.id(), new AdjustStock(MovementType.ISSUE, 4, "Concurrent order"));
                return true;
            } catch (ApiException e) {
                assertThat(e.status()).isEqualTo(HttpStatus.CONFLICT);
                return false;
            }
        };
        try {
            Future<Boolean> a = workers.submit(issue);
            Future<Boolean> b = workers.submit(issue);
            start.countDown();
            // Exactly one issue succeeds; the second sees the updated locked stock.
            assertThat(java.util.List.of(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
            assertThat(service.get(product.id()).stock()).isEqualTo(1);
            assertThat(service.history(product.id())).hasSize(1);
        } finally {
            workers.shutdownNow();
        }
    }
}
