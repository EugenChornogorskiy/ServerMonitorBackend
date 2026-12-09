package server.monitor.backend.db.productFiles;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import server.monitor.backend.db.products.Product;

import java.time.Instant;

@Entity
@Table(name = "product_files")
@Getter
@NoArgsConstructor
public class ProductFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    private String fileName;
    private String contentType;
    private long size;
    private Instant uploadedAt;

    @Basic(fetch = FetchType.LAZY)
    private byte[] data;

    public ProductFile(Product product, String fileName, String contentType, long size, byte[] data) {
        this.product = product;
        this.fileName = fileName;
        this.contentType = contentType;
        this.size = size;
        this.data = data;
        this.uploadedAt = Instant.now();
    }
}