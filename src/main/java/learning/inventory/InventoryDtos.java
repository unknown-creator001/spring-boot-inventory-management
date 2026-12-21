package learning.inventory;

import java.math.BigDecimal;
import java.time.Instant;
import jakarta.validation.constraints.*;

/**
 * The API accepts validated input records and returns response records, never
 * raw JPA entities. This avoids exposing lazy relationships or internal fields.
 */
public final class InventoryDtos {
    private InventoryDtos() {}

    /**
     * SKU: 2–32 ASCII letters, digits or hyphens, starting with a letter/digit.
     * BigDecimal values must be positive with at most two fractional digits.
     * Integer wrappers let @NotNull distinguish missing fields from zero.
     */
    public record CreateProduct(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9-]{1,31}") String sku,
            @NotBlank @Size(max = 120) String name,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal unitPrice,
            @NotNull @Min(0) Integer initialStock) {}

    /** Quantity is always positive; type determines the arithmetic direction. */
    public record AdjustStock(
            @NotNull MovementType type,
            @NotNull @Positive Integer quantity,
            @NotBlank @Size(max = 200) String reason) {}

    /** Map an entity to a JSON-friendly, immutable snapshot. */
    public record ProductResponse(Long id, String sku, String name, BigDecimal unitPrice, int stock) {
        public static ProductResponse from(Product p) {
            return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getUnitPrice(), p.getStock());
        }
    }

    /** Include relationship ID, not a nested Hibernate proxy or entity. */
    public record MovementResponse(Long id, Long productId, MovementType type, int quantity,
                                   int stockAfter, String reason, Instant createdAt) {
        public static MovementResponse from(StockMovement m) {
            return new MovementResponse(m.getId(), m.getProduct().getId(), m.getType(),
                    m.getQuantity(), m.getStockAfter(), m.getReason(), m.getCreatedAt());
        }
    }
}
