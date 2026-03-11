package football.information.modai.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data // Generates getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor // Generates a no-args constructor
@AllArgsConstructor // Generates an all-args constructor
@Entity // Marks this class as a JPA entity to map it to a database table
@Table(name = "league")
public class League {

    @Id // Marks this field as the primary key
    @Column(name = "league_id") // Add this annotation to match the database column
    private int leagueId;

    @Column(nullable = false) // Ensures the 'name' column cannot be null
    private String name;

    private String logo;

    @Column(name = "name_country", nullable = false) // Maps this field to 'name_country' column in the database
    private String nameCountry;
}
