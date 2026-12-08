package server.monitor.backend.models;


import java.time.Duration;

public record ProductPrivilegeToSend(PrivilegeToSend privilege, Duration durationDays){}

