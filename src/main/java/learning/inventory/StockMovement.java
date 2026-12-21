package learning.inventory;

import java.time.Instant;
import jakarta.persistence.*;

/**
 * Append-only audit entity: records why one product's stock changed.
 * The stock row and movement row are persisted within a single transaction.
 */
@Entity
@Table(name = "stock_movements")
public class StockMovement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Many movements may reference one product. The foreign key prevents
     * references to nonexistent products. LAZY loads the product only if needed.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Persist enum names, not ordinal positions that could change on reordering.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MovementType type;

    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false)
    private int stockAfter;
    @Column(nullable = false, length = 200)
    private String reason;
    @Column(nullable = false)
    private Instant createdAt;

    protected StockMovement() {}

    /** Capture the product, operation and balance at the time of the successful change. */
    public StockMovement(Product product, MovementType type, int quantity, int stockAfter, String reason) {
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.stockAfter = stockAfter;
        this.reason = reason;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public MovementType getType() { return type; }
    public int getQuantity() { return quantity; }
    public int getStockAfter() { return stockAfter; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
