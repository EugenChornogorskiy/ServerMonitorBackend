package server.monitor.backend.db.purchases;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Purchase> findByUserIdAndCode(long id,String code);
    List<Purchase> findByUserKeycloakId(String id);

    @Query("""
       select distinct p from Purchase p
       join fetch p.product pr
       left join fetch pr.items pi
       left join fetch pi.item
       left join fetch pr.privileges pp
       left join fetch pp.privilege
       """)
    List<Purchase> findAllWithProduct();

    @Query("""
       select distinct p from Purchase p
       join fetch p.product pr
       left join fetch pr.items pi
       left join fetch pi.item
       left join fetch pr.privileges pp
       left join fetch pp.privilege
       where p.user.keycloakId = :sub
       """)
    List<Purchase> findByUserKeycloakIdWithProduct(@Param("sub") String sub);
}