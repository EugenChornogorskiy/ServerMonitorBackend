package server.monitor.backend.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.productFiles.ProductFile;
import server.monitor.backend.db.productFiles.ProductFileRepository;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.models.ProductFileInfo;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class ProductFileService {
    public final long MAX_SIZE;
    public static final Set<String> ALLOWED_TYPES = Set.of("image/png", "image/jpeg", "application/pdf");

    private final ProductRepository productRepository;
    private final ProductFileRepository productFileRepository;

    public ProductFileService(ProductRepository productRepository, ProductFileRepository productFileRepository, @Value("${files.max-size}") long maxSize) {
        this.productRepository = productRepository;
        this.productFileRepository = productFileRepository;
        this.MAX_SIZE = maxSize;
    }

    @Transactional
    public ProductFileInfo upload(long productId, MultipartFile file) throws IOException {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND));

        if (file.isEmpty()) {
            throw new BusinessException(BusinessExceptionReason.FILE_EMPTY);
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException(BusinessExceptionReason.FILE_TOO_LARGE);
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new BusinessException(BusinessExceptionReason.FILE_TYPE_NOT_ALLOWED);
        }

        String fileName = StringUtils.getFilename(StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename())));

        ProductFile saved = productFileRepository.save(
                new ProductFile(product, fileName, file.getContentType(), file.getSize(), file.getBytes()));
        return new ProductFileInfo(saved.getId(), saved.getFileName(), saved.getContentType(), saved.getSize());
    }

    @Transactional(readOnly = true)
    public List<ProductFileInfo> list(long productId) {
        if (!productRepository.existsById(productId)) {
            throw new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND);
        }
        return productFileRepository.findInfoByProductId(productId);
    }

    @Transactional(readOnly = true)
    public ProductFile download(long fileId) {
        ProductFile file = productFileRepository.findById(fileId)
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.FILE_NOT_FOUND));
        file.getData();
        return file;
    }
}
