package football.information.modai.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data // Generates getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor // Generates a no-args constructor
@AllArgsConstructor // Generates an all-args constructor
@Entity
@Table(name = "fixture")
public class Fixture {
    @Id
    private int fixtureId;

    private String timezone;

    private String status;

    @Temporal(TemporalType.TIMESTAMP) // Mark date as a timestamp
    private Date timeStart;

    private String date;

    private int leagueId;

    @Column(nullable = false) // Ensures the 'name' column cannot be null
    private String leagueName;

    private String leagueLogo;

    private String leagueCountry;

    private int idHome;
    private String nameHome;
    private String logoHome;

    private int idAway;
    private String nameAway;
    private String logoAway;

    private String scoreHome;
    private String scoreAway;

    private String oddHome;
    private String oddAway;

    private Integer venueId;
    private String venueName;
    private String venueCity;
    private String refereeName;
    private Integer parentFixtureId;

    public Fixture(int fixtureId, String timezone, String status, Date timeStart, String date, int leagueId, String leagueName, String leagueLogo, String leagueCountry, int idHome, String nameHome, String logoHome, int idAway, String nameAway, String logoAway, String scoreHome, String scoreAway, Integer venueId, String venueName, String venueCity, String refereeName, Integer parentFixtureId) {
        this.fixtureId = fixtureId;
        this.timezone = timezone;
        this.status = status;
        this.timeStart = timeStart;
        this.date = date;
        this.leagueId = leagueId;
        this.leagueName = leagueName;
        this.leagueLogo = leagueLogo;
        this.leagueCountry = leagueCountry;
        this.idHome = idHome;
        this.nameHome = nameHome;
        this.logoHome = logoHome;
        this.idAway = idAway;
        this.nameAway = nameAway;
        this.logoAway = logoAway;
        this.scoreHome = scoreHome;
        this.scoreAway = scoreAway;
        this.venueId = venueId;
        this.venueName = venueName;
        this.venueCity = venueCity;
        this.refereeName = refereeName;
        this.parentFixtureId = parentFixtureId;
    }

    public Fixture(int fixtureId, String timezone, String status, Date timeStart, String date, int leagueId,
                   String leagueName, String leagueLogo, String leagueCountry, int idHome, String nameHome, String logoHome, int idAway, String nameAway, String logoAway, Integer venueId, String venueName, String venueCity, String refereeName, String oddHome, String oddAway, Integer parentFixtureId) {
        this.fixtureId = fixtureId;
        this.timezone = timezone;
        this.status = status;
        this.timeStart = timeStart;
        this.date = date;
        this.leagueId = leagueId;
        this.leagueName = leagueName;
        this.leagueLogo = leagueLogo;
        this.leagueCountry = leagueCountry;
        this.idHome = idHome;
        this.nameHome = nameHome;
        this.logoHome = logoHome;
        this.idAway = idAway;
        this.nameAway = nameAway;
        this.logoAway = logoAway;
        this.venueId = venueId;
        this.venueName = venueName;
        this.venueCity = venueCity;
        this.refereeName = refereeName;
        this.oddHome = oddHome;
        this.oddAway = oddAway;
        this.parentFixtureId = parentFixtureId;
    }
}
