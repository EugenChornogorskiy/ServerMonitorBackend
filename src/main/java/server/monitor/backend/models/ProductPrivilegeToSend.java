package server.monitor.backend.models;


import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;

import java.time.Duration;

public record ProductPrivilegeToSend(PrivilegeToSend privilege, Long durationDays){
    public ProductPrivilegeToSend(ProductPrivilege privilege){
        this(
                new PrivilegeToSend(privilege.getPrivilege()),
                privilege.getDurationDays()
        );
    }
}

