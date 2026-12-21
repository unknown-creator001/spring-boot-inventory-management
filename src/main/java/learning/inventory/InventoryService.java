package learning.inventory;

import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import learning.inventory.InventoryDtos.*;

/**
 * Business/use-case layer. Each public method has a transaction boundary.
 * Spring opens a database transaction when the controller invokes this bean.
 * An unchecked exception rolls back the transaction; a successful return commits.
 */
@Service
public class InventoryService {
    private final ProductRepository products;
    private final MovementRepository movements;

    public InventoryService(ProductRepository products, MovementRepository movements) {
        this.products = products;
        this.movements = movements;
    }

    /** Register a unique SKU. A DB unique constraint is the final race-safe safeguard. */
    @Transactional
    public ProductResponse create(CreateProduct request) {
        String sku = request.sku().toUpperCase(Locale.ROOT);
        if (products.existsBySku(sku)) throw ApiException.conflict("SKU already exists.");
        Product product = new Product(sku, request.name().strip(),
                request.unitPrice().setScale(2, RoundingMode.UNNECESSARY), request.initialStock());
        // Flush sends INSERT to the database now, so constraint errors surface here.
        return ProductResponse.from(products.saveAndFlush(product));
    }

    /** Read-only operations do not change business state. */
    @Transactional(readOnly = true)
    public ProductResponse get(long id) {
        return ProductResponse.from(requireProduct(id));
    }

    /** Optional low-stock threshold (inclusive); reject impossible negative thresholds. */
    @Transactional(readOnly = true)
    public List<ProductResponse> list(Integer lowStock) {
        if (lowStock != null && lowStock < 0) throw ApiException.badRequest("lowStock must be nonnegative.");
        List<Product> result = lowStock == null ? products.findAllByOrderByIdAsc()
                : products.findByStockLessThanEqualOrderByIdAsc(lowStock);
        return result.stream().map(ProductResponse::from).toList();
    }

    /**
     * Stock and history change in ONE transaction. Lock first, then validate
     * against the current stock. Without a lock, two requests can read the same
     * old stock and both incorrectly succeed.
     */
    @Transactional
    public MovementResponse adjust(long id, AdjustStock request) {
        Product product = products.findForUpdate(id)
                .orElseThrow(() -> ApiException.notFound("Product not found."));
        int next;
        if (request.type() == MovementType.RECEIVE) {
            try {
                // addExact detects int overflow rather than silently wrapping to negative.
                next = Math.addExact(product.getStock(), request.quantity());
            } catch (ArithmeticException e) {
                throw ApiException.conflict("Stock limit exceeded.");
            }
        } else {
            if (request.quantity() > product.getStock()) throw ApiException.conflict("Insufficient stock.");
            next = product.getStock() - request.quantity();
        }
        // JPA dirty checking saves the changed managed Product at flush/commit.
        product.changeStock(next);
        StockMovement movement = new StockMovement(product, request.type(), request.quantity(),
                next, request.reason().strip());
        // Both INSERT and UPDATE commit, or both roll back on failure.
        return MovementResponse.from(movements.save(movement));
    }

    /** Validate that the product exists, then map history inside the transaction. */
    @Transactional(readOnly = true)
    public List<MovementResponse> history(long id) {
        requireProduct(id);
        return movements.findByProduct_IdOrderByIdDesc(id).stream().map(MovementResponse::from).toList();
    }

    /** Centralize not-found logic to keep read methods concise. */
    private Product requireProduct(long id) {
        return products.findById(id).orElseThrow(() -> ApiException.notFound("Product not found."));
    }
}
