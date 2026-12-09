package server.monitor.backend.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;

import java.util.List;

@Service
public class ProductCsvService {
    private final ProductRepository productRepository;

    public ProductCsvService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public String exportCsv() {
        List<Product> products = productRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("id,name,price\r\n");
        for (Product p : products) {
            sb.append(p.getId()).append(',')
                    .append(escape(p.getName())).append(',')
                    .append(p.getPrice()).append("\r\n");
        }
        return sb.toString();
    }

    static String escape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}