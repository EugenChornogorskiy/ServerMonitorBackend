package server.monitor.backend.models;

import server.monitor.backend.db.productPrivilege.ProductPrivilege;

public record ProductPrivilegeToSend(PrivilegeToSend privilege, Long durationDays){
    public ProductPrivilegeToSend(ProductPrivilege privilege){
        this(
                new PrivilegeToSend(privilege.getPrivilege()),
                privilege.getDurationDays()
        );
    }
}

