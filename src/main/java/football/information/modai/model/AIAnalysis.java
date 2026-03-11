package football.information.modai.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Generates getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor // Generates a no-args constructor
@AllArgsConstructor // Generates an all-args constructor
@Entity // Marks this class as a JPA entity to map it to a database table
@Table(name = "aiAnalysis")
public class AIAnalysis {

    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int aiId;
    private int fixtureId;
    @Column(columnDefinition = "TEXT")
    private String analysis;
    @Column(columnDefinition = "TEXT")
    private String prompt;
}
