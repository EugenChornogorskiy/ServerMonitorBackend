package server.monitor.backend.models;

import server.monitor.backend.db.privileges.Privilege;

public record PrivilegeToSend(long id, String name, String description, String type){
    public PrivilegeToSend(Privilege privilege){
        this(
                privilege.getId(),
                privilege.getName(),
                privilege.getDescription(),
                privilege.getType()
        );
    }
}

