package server.monitor.backend.db.productItems;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductItemRepository extends JpaRepository<ProductItem, Long> {
    @Query("""
       select pi from ProductItem pi
       join fetch pi.item
       where pi.product.id = :productId
       """)
    List<ProductItem> findByProductId(@Param("productId") long productId);
}
