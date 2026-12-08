package server.monitor.backend.db.users;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "player_id", unique = true)
    private UUID playerId;

    @Column(unique = true, nullable = false)
    private String keycloakId;

    private Long money_spend = 0L;
    private String username;
    private String nickname;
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
}
