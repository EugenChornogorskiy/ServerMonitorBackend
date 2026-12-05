package server.monitor.backend.db.users;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "player_id", unique = true)
    private UUID playerId;

    @Column(unique = true, nullable = false)
    private String keycloakId;

    private Long money_spend;
    private String username;
    private String email;
    @Column(nullable = false, unique = true, length = 8)
    private String code;

    public User(Long id, UUID playerId, Long money_spend, String username, String email, String code) {
        this.id = id;
        this.playerId = playerId;
        this.money_spend = money_spend;
        this.username = username;
        this.email = email;
        this.code = code;
    }

    public User() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID player_id) {
        this.playerId = player_id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String nickname) {
        this.username = nickname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKeycloakId() {
        return keycloakId;
    }

    public void setKeycloakId(String keycloakId) {
        this.keycloakId = keycloakId;
    }
}
