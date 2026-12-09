package server.monitor.backend.models;

import java.util.List;

public record ProductToSend(long id, String name, List<ProductItemToSend> items, List<ProductPrivilegeToSend> privileges, long price, Long version){}

