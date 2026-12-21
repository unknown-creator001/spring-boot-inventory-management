package learning.inventory;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Persistence interface for the movement ledger; Product_Id follows the entity relationship. */
public interface MovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findByProduct_IdOrderByIdDesc(long productId);
}
