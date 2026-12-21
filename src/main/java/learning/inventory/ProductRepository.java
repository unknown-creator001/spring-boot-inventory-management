package learning.inventory;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data creates the implementation automatically at startup.
 * JpaRepository provides findById, save, delete and other standard operations.
 * Method names below are translated into database queries.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySku(String sku);
    Optional<Product> findBySku(String sku);
    List<Product> findAllByOrderByIdAsc();
    List<Product> findByStockLessThanEqualOrderByIdAsc(int threshold);

    /**
     * Acquire an exclusive database row lock before reading and modifying stock.
     * Another stock adjustment for this product must wait until this transaction
     * commits/rolls back. Call only from a transactional service method.
     * JPQL uses entity/property names rather than SQL table/column names.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findForUpdate(@Param("id") long id);
}
