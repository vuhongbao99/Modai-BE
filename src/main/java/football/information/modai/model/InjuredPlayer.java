package football.information.modai.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Generates getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor // Generates a no-args constructor
@AllArgsConstructor // Generates an all-args constructor
@Entity
@Table(name = "injured_player")
public class InjuredPlayer {
    @Id
    private int playerId;
    private String name;
    private String typeInjure;
    private String reasonInjure;
    private String photo;
    private int teamId;
    private String teamName;
    private String teamLogo;
    private int fixtureId;
}
