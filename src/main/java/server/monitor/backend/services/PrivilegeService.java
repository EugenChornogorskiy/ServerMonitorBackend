package server.monitor.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import server.monitor.backend.controllers.PrivilegeController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.productItems.ProductItemRepository;
import server.monitor.backend.db.productPrivilege.ProductPrivilegeRepository;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.models.ProductItemToSend;
import server.monitor.backend.models.ProductPrivilegeToSend;

import java.util.List;

@Service
public class PrivilegeService {
    private final ProductRepository productRepository;
    private final PrivilegeRepository privilegeRepository;
    private final ProductPrivilegeRepository productPrivilegeRepository;
    public PrivilegeService(ProductRepository productRepository, ProductPrivilegeRepository productPrivilegeRepository,
                            PrivilegeRepository privilegeRepository){
        this.productRepository = productRepository;
        this.productPrivilegeRepository = productPrivilegeRepository;
        this.privilegeRepository = privilegeRepository;
    }
    public List<ProductPrivilegeToSend> getPrivilegeByProduct(long id) {
        if (!productRepository.existsById(id)) {
            throw new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND);
        }
        return productPrivilegeRepository.findByProductId(id).stream().map(ProductPrivilegeToSend::new).toList();
    }
    @Transactional
    public void createPrivilege(PrivilegeController.CreatePrivilege request){
        Privilege privilege = new Privilege();
        privilege.setName(request.name());
        privilege.setDescription(request.description());
        privilege.setType(request.type());
        privilegeRepository.save(privilege);
    }
}