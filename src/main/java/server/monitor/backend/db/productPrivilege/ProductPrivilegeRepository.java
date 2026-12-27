package server.monitor.backend.db.productPrivilege;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductPrivilegeRepository extends JpaRepository<ProductPrivilege, Long> {
    @Query("""
       select pr from ProductPrivilege pr
       join fetch pr.privilege
       where pr.product.id = :productId
       """)
    List<ProductPrivilege> findByProductId(@Param("productId") long productId);
}
