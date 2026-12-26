package server.monitor.backend.db.productPrivilege;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.products.Product;

import java.io.Serializable;
import java.util.List;

public interface ProductPrivilegeRepository extends JpaRepository<ProductPrivilege, Long> {
    @Query("""
       select pr from ProductPrivilege pr
       join fetch pr.privilege
       where pr.product.id = :productId
       """)
    List<ProductPrivilege> findByProductId(@Param("productId") long productId);
}
