package learning.inventory;

import java.math.BigDecimal;
import jakarta.persistence.*;

/**
 * JPA entity: Hibernate maps each Product object to a row of the products table.
 * The no-argument constructor exists for JPA; application code uses the other one.
 * Fields are private, and the entity controls how its stock may change.
 */
@Entity
@Table(name = "products", uniqueConstraints = @UniqueConstraint(name = "uk_product_sku", columnNames = "sku"))
public class Product {
    /** Database-generated primary key; null before the first insert. */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Stock keeping unit is a unique business identifier separate from the ID. */
    @Column(nullable = false, length = 32)
    private String sku;

    @Column(nullable = false, length = 120)
    private String name;

    /** Fixed decimal precision avoids the rounding problems of binary floating point. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int stock;

    // Required by JPA. Protected prevents accidental empty entities in normal code.
    protected Product() {}

    public Product(String sku, String name, BigDecimal unitPrice, int stock) {
        this.sku = sku;
        this.name = name;
        this.unitPrice = unitPrice;
        this.stock = stock;
    }

    // Getters provide read access without exposing public setters.
    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getStock() { return stock; }

    /** Enforce the nonnegative-stock invariant even if service logic changes later. */
    public void changeStock(int newStock) {
        if (newStock < 0) throw ApiException.conflict("Insufficient stock.");
        this.stock = newStock;
    }
}
