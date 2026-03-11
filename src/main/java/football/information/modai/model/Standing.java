package football.information.modai.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Generates getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor // Generates a no-args constructor
@AllArgsConstructor // Generates an all-args constructor
@Entity // Marks this class as a JPA entity to map it to a database table
@Table(name = "standing")
public class Standing {

    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int standingId;

    private int leagueId;

    private int teamId;

    private int rank;

    @Column(nullable = false) // Enforce that name cannot be null
    private String name;

    private String logo;
    private int totalGames;
    private int totalWins;
    private int totalLosses;
    private int totalDraws;
    private int goalsFor;
    private int goalsAgainst;
    private int goalDifference;
    private int totalPoints;
    private String season;

    public Standing(int leagueId, int teamId, int rank, String name, String logo, int totalGames, int totalWins, int totalLosses, int totalDraws, int goalsFor, int goalsAgainst, int goalDifference, int totalPoints, String season) {
        this.leagueId = leagueId;
        this.teamId = teamId;
        this.rank = rank;
        this.name = name;
        this.logo = logo;
        this.totalGames = totalGames;
        this.totalWins = totalWins;
        this.totalLosses = totalLosses;
        this.totalDraws = totalDraws;
        this.goalsFor = goalsFor;
        this.goalsAgainst = goalsAgainst;
        this.goalDifference = goalDifference;
        this.totalPoints = totalPoints;
        this.season = season;
    }
}