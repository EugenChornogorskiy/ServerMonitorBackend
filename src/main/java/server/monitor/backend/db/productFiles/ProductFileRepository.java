package server.monitor.backend.db.productFiles;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import server.monitor.backend.models.ProductFileInfo;

import java.util.List;

public interface ProductFileRepository extends JpaRepository<ProductFile, Long> {

    @Query("""
           select new server.monitor.backend.models.ProductFileInfo(f.id, f.fileName, f.contentType, f.size)
           from ProductFile f
           where f.product.id = :productId
           order by f.id
           """)
    List<ProductFileInfo> findInfoByProductId(@Param("productId") long productId);
}