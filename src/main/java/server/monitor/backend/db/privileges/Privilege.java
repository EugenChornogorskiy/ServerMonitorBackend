package server.monitor.backend.db.privileges;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import server.monitor.backend.models.PrivilegeToSend;


@Entity
@Table(name = "privileges")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Privilege {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String type;

    public PrivilegeToSend getPrivilegeToSend(){
        return new PrivilegeToSend(
                this.id,
                this.name,
                this.description,
                this.type
        );
    }
}
