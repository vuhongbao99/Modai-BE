package football.information.modai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import football.information.modai.model.Statistic;
import football.information.modai.repository.StatisticRepository;
import football.information.modai.service.FootballApiService;
import football.information.modai.service.StatisticService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class StatisticServiceImpl implements StatisticService {

    private final FootballApiService footballApiService;
    private final ObjectMapper objectMapper;
    private final StatisticRepository statisticRepository;
    private static final List<String> TIMELINESMATCH = List.of("0-15", "16-30", "31-45", "46-60", "61-75", "76-90");

    public StatisticServiceImpl(FootballApiService footballApiService, StatisticRepository statisticRepository) {
        this.footballApiService = footballApiService;
        this.statisticRepository = statisticRepository;
        this.objectMapper = new ObjectMapper();
    }

    public static Map<String, Integer> extractMap15min(JsonNode parentNode) {
        Map<String, Integer> resultMap = new HashMap<>();
        TIMELINESMATCH.forEach(s -> {
            Integer value = parentNode.path(s).path("total").isNull() ? null :
                    parentNode.path(s).path("total").asInt();
            resultMap.put(s, value);
        });
        return resultMap;
    }

    public static Map<String, String> extractPercentageMap15min(JsonNode parentNode) {
        Map<String, String> resultMap = new HashMap<>();
        TIMELINESMATCH.forEach(s -> {
            String value = parentNode.path(s).path("percentage").isNull() ? null :
                    parentNode.path(s).path("percentage").asText();
            resultMap.put(s, value);
        });
        return resultMap;
    }

    @Override
    public Statistic getStatisticByFixtureId(int fixtureId) {
        // Check the database first
        Optional<Statistic> existingStatistic = statisticRepository.findByFixtureId(fixtureId);

        // If found, return the existing statistic
        if (existingStatistic.isPresent()) {
            return existingStatistic.get();
        }

        // If not found, make the API call to fetch the fixture's statistics
        Map<String, String> params = new HashMap<>();
        params.put("fixture", String.valueOf(fixtureId));
        String response = footballApiService.callApi("predictions", params);

        try {
            // Parse the JSON response
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode responseNode = jsonNode.path("response");

            // Check if responseNode is empty
            if (responseNode.isEmpty()) {
                log.info("No statistics found for the given fixture ID");
                return new Statistic();
            }

            // Extract prediction data
            JsonNode predictionData = responseNode.get(0); // Assuming there's one response object

            JsonNode teams = predictionData.path("teams");
            JsonNode comparisons = predictionData.path("comparison");

            // Create the Statistic entity
            Statistic statistic = new Statistic();
            statistic.setFixtureId(fixtureId);

            JsonNode homes = teams.path("home");
            JsonNode aways = teams.path("away");

            JsonNode homeLeagues = homes.path("league");
            JsonNode awayLeagues = aways.path("league");

            statistic.setIdHome(homes.path("id").asInt());
            statistic.setIdAway(aways.path("id").asInt());

            // Extract home and away form and stats
            statistic.setHomeForm(homeLeagues.path("form").asText());
            statistic.setAwayForm(awayLeagues.path("form").asText());

            statistic.setHomeTotalGoals(homeLeagues.path("goals").path("for").path("total").path("total")
                    .asInt());
            statistic.setAwayTotalGoals(awayLeagues.path("goals").path("for").path("total").path("total")
                    .asInt());

            statistic.setHomeTotalGoalsAgainst(homeLeagues.path("goals").path("against").path("total")
                    .path("total").asInt());
            statistic.setAwayTotalGoalsAgainst(awayLeagues.path("goals").path("against").path("total")
                    .path("total").asInt());

            statistic.setHomeTotalWins(homeLeagues.path("fixtures").path("wins").path("total").asInt());
            statistic.setAwayTotalWins(awayLeagues.path("fixtures").path("wins").path("total").asInt());

            statistic.setHomeTotalDraws(homeLeagues.path("fixtures").path("draws").path("total").asInt());
            statistic.setAwayTotalDraws(awayLeagues.path("fixtures").path("draws").path("total").asInt());

            statistic.setHomeTotalLosses(homeLeagues.path("fixtures").path("loses").path("total").asInt());
            statistic.setAwayTotalLosses(awayLeagues.path("fixtures").path("loses").path("total").asInt());

            statistic.setHomeGoalsEach15Min(extractMap15min(homeLeagues.path("goals").path("for")
                    .path("minute")));
            statistic.setAwayGoalsEach15Min(extractMap15min(awayLeagues.path("goals").path("for")
                    .path("minute")));

            statistic.setHomeGoalsPercentageEach15Min(extractPercentageMap15min(homeLeagues.path("goals")
                    .path("for").path("minute")));
            statistic.setAwayGoalsPercentageEach15Min(extractPercentageMap15min(awayLeagues.path("goals")
                    .path("for").path("minute")));

            statistic.setHomeGoalsAgainstEach15Min(extractMap15min(homeLeagues.path("goals").path("against")
                    .path("minute")));
            statistic.setAwayGoalsAgainstEach15Min(extractMap15min(awayLeagues.path("goals").path("against")
                    .path("minute")));

            statistic.setHomeGoalsAgainstPercentageEach15Min(extractPercentageMap15min(homeLeagues.path("goals")
                    .path("against").path("minute")));
            statistic.setAwayGoalsAgainstPercentageEach15Min(extractPercentageMap15min(awayLeagues.path("goals")
                    .path("against").path("minute")));

            statistic.setHomeYellowCardsEach15Min(extractMap15min(homeLeagues.path("cards").path("yellow")));
            statistic.setAwayYellowCardsEach15Min(extractMap15min(awayLeagues.path("cards").path("yellow")));

            statistic.setHomeYellowCardsPercentageEach15Min(extractPercentageMap15min(homeLeagues.path("cards")
                    .path("yellow")));
            statistic.setAwayYellowCardsPercentageEach15Min(extractPercentageMap15min(awayLeagues.path("cards")
                    .path("yellow")));

            statistic.setHomeFormComparisonPercent(comparisons.path("form").path("home").asText());
            statistic.setAwayFormComparisonPercent(comparisons.path("form").path("away").asText());

            statistic.setHomeAttComparisonPercent(comparisons.path("att").path("home").asText());
            statistic.setAwayAttComparisonPercent(comparisons.path("att").path("away").asText());

            statistic.setHomeDefComparisonPercent(comparisons.path("def").path("home").asText());
            statistic.setAwayDefComparisonPercent(comparisons.path("def").path("away").asText());

            statistic.setHomePoissonComparisonPercent(comparisons.path("poisson_distribution").path("home").asText());
            statistic.setAwayPoissonComparisonPercent(comparisons.path("poisson_distribution").path("away").asText());

            statistic.setHomeH2HComparisonPercent(comparisons.path("h2h").path("home").asText());
            statistic.setAwayH2HComparisonPercent(comparisons.path("h2h").path("away").asText());

            statistic.setHomeGoalsComparisonPercent(comparisons.path("goals").path("home").asText());
            statistic.setAwayGoalsComparisonPercent(comparisons.path("goals").path("away").asText());

            // Save the new statistic to the database and return it
            return statisticRepository.save(statistic);

        } catch (Exception e) {
            throw new RuntimeException("Error processing fixture prediction response", e);
        }
    }
}