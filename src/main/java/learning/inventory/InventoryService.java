package learning.inventory;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import learning.inventory.InventoryDtos.*;

/**
 * Implement service rules in order. The transaction annotations, entities and
 * repository declarations are provided as a learning scaffold.
 */
@Service
public class InventoryService {
    private final ProductRepository products;
    private final MovementRepository movements;

    public InventoryService(ProductRepository products, MovementRepository movements) {
        this.products = products;
        this.movements = movements;
    }

    /** TODO milestone 1: normalize SKU, check duplicates, create and map response. */
    @Transactional
    public ProductResponse create(CreateProduct request) {
        throw new UnsupportedOperationException("TODO: register");
    }

    /** TODO milestone 1: find required product and return snapshot. */
    @Transactional(readOnly = true)
    public ProductResponse get(long id) {
        throw new UnsupportedOperationException("TODO: get");
    }

    /** TODO milestone 1: validate threshold and map query results. */
    @Transactional(readOnly = true)
    public List<ProductResponse> list(Integer lowStock) {
        throw new UnsupportedOperationException("TODO: list");
    }

    /**
     * TODO milestone 2: use findForUpdate within this transaction; compute
     * next balance safely, reject insufficient stock/overflow, change entity
     * and save one movement. A failure must roll back both writes.
     */
    @Transactional
    public MovementResponse adjust(long id, AdjustStock request) {
        throw new UnsupportedOperationException("TODO: adjust");
    }

    /** TODO milestone 2: verify product then retrieve and map movements. */
    @Transactional(readOnly = true)
    public List<MovementResponse> history(long id) {
        throw new UnsupportedOperationException("TODO: history");
    }

    private Product requireProduct(long id) {
        return products.findById(id).orElseThrow(() -> ApiException.notFound("Product not found."));
    }
}
