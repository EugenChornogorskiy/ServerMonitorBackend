package server.monitor.backend.db.productItems;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductItemRepository extends JpaRepository<ProductItem, Long> {
    @Query("""
       select pi from ProductItem pi
       join fetch pi.item
       where pi.product.id = :productId
       """)
    List<ProductItem> findByProductId(@Param("productId") long productId);
}
