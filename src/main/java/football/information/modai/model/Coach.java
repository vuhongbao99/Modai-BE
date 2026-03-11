package football.information.modai.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data // Generates getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor // Generates a no-args constructor
@AllArgsConstructor // Generates an all-args constructor
@Entity
@Table(name = "coach")
public class Coach {
    @Id
    private int coachId;
    private String name;
    private int age;
    private String nationality;
    private String photo;
    private int teamId;
    private String teamName;
    private String teamLogo;
    private Date startDate;

}
