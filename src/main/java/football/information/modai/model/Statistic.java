package football.information.modai.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data // Generates getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor // Generates a no-args constructor
@AllArgsConstructor // Generates an all-args constructor
@Entity
@Table(name = "statistic")
public class Statistic {
    @Id
    private int fixtureId;

    private int idHome;
    private String homeForm;
    private int homeTotalWins;
    private int homeTotalDraws;
    private int homeTotalLosses;
    private int homeTotalGoals;
    private int homeTotalGoalsAgainst;

    @ElementCollection
    private Map<String, Integer> homeGoalsEach15Min;
    @ElementCollection
    private Map<String, String> homeGoalsPercentageEach15Min;
    @ElementCollection
    private Map<String, Integer> homeGoalsAgainstEach15Min;
    @ElementCollection
    private Map<String, String> homeGoalsAgainstPercentageEach15Min;
    @ElementCollection
    private Map<String, Integer> homeYellowCardsEach15Min;
    @ElementCollection
    private Map<String, String> homeYellowCardsPercentageEach15Min;


    private int idAway;
    private String awayForm;
    private int awayTotalWins;
    private int awayTotalDraws;
    private int awayTotalLosses;
    private int awayTotalGoals;
    private int awayTotalGoalsAgainst;

    @ElementCollection
    private Map<String, Integer> awayGoalsEach15Min;
    @ElementCollection
    private Map<String, String> awayGoalsPercentageEach15Min;
    @ElementCollection
    private Map<String, Integer> awayGoalsAgainstEach15Min;
    @ElementCollection
    private Map<String, String> awayGoalsAgainstPercentageEach15Min;
    @ElementCollection
    private Map<String, Integer> awayYellowCardsEach15Min;
    @ElementCollection
    private Map<String, String> awayYellowCardsPercentageEach15Min;

    private String homeFormComparisonPercent;
    private String awayFormComparisonPercent;
    private String homeAttComparisonPercent;
    private String awayAttComparisonPercent;
    private String homeDefComparisonPercent;
    private String awayDefComparisonPercent;
    private String homePoissonComparisonPercent;
    private String awayPoissonComparisonPercent;
    private String homeH2HComparisonPercent;
    private String awayH2HComparisonPercent;
    private String homeGoalsComparisonPercent;
    private String awayGoalsComparisonPercent;
}
