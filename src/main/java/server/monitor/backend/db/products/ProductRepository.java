package server.monitor.backend.db.products;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("""
       select distinct pr from Product pr
       left join fetch pr.items pi
       left join fetch pi.item
       left join fetch pr.privileges pp
       left join fetch pp.privilege
       """)
    List<Product> findAllWithDetails();
    @Query("""
       select distinct pr from Product pr
       left join fetch pr.items pi
       left join fetch pi.item
       left join fetch pr.privileges pp
       left join fetch pp.privilege
       where pr.id = :id
       """)
    Optional<Product> findWithDetails(@Param("id") long id);
}