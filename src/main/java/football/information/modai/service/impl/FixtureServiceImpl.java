package football.information.modai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import football.information.modai.exception.CustomException;
import football.information.modai.model.Fixture;
import football.information.modai.model.bet.Bet;
import football.information.modai.model.bet.BetValue;
import football.information.modai.model.bet.Bookmaker;
import football.information.modai.repository.FixtureRepository;
import football.information.modai.service.FixtureService;
import football.information.modai.service.FootballApiService;
import football.information.modai.service.OddsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static football.information.modai.util.DateUtil.formatDateToString;
import static football.information.modai.util.DateUtil.getDate;

@Slf4j
@Service
public class FixtureServiceImpl implements FixtureService {

    private final FootballApiService footballApiService;
    private final ObjectMapper objectMapper;
    private final FixtureRepository fixtureRepository;
    private final OddsService oddsService;

    public FixtureServiceImpl(FootballApiService footballApiService, FixtureRepository fixtureRepository, OddsService oddsService) {
        this.footballApiService = footballApiService;
        this.fixtureRepository = fixtureRepository;
        this.oddsService = oddsService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Fetches the upcoming fixtures using the Football API.
     *
     * @return A Mono<List<Fixture>>> containing fixtures in JSON format
     */
    @Override
    public List<Fixture> getFixtures(String date) {
        return getFixturesByStatus(date,  null);
    }

    /**
     * Fetches the upcoming fixtures using the Football API.
     *
     * @return A Mono<List<Fixture>>> containing upcoming fixtures in JSON format
     */
    @Override
    public List<Fixture> getUpcomingFixtures(String date) {
        return getFixturesByStatus(date, "NS");
    }

    /**
     * Fetches the completed fixtures using the Football API.
     *
     * @return A Mono<List<Fixture>>> containing completed fixtures in JSON format
     */
    @Override
    public List<Fixture> getCompletedFixtures(String date) {
        return getFixturesByStatus(date, "FT");
    }

    public List<Fixture> getFixturesByStatus(String date, String status) {
        // Parse the date string and handle exceptions
        LocalDate inputDate;
        try {
            inputDate = LocalDate.parse(date);
        } catch (Exception e) {
            throw new CustomException("Invalid date format. Please use 'YYYY-MM-DD'.");
        }

        Optional<List<Fixture>> fixturesOptional;
        if (status == null || status.isBlank()) {
            fixturesOptional = fixtureRepository.findByDate(date);
        } else {
            fixturesOptional = fixtureRepository.findByDateAndStatus(date, status);
        }

        if (fixturesOptional.isPresent() && !CollectionUtils.isEmpty(fixturesOptional.get())) {
            return fixturesOptional.get(); // Return from DB
        }

        // Validate the date based on the status
        if ("NS".equals(status) && inputDate.isBefore(LocalDate.now())) {
            throw new CustomException("The provided date cannot be in the past.");
        }

        if ("FT".equals(status) && inputDate.isAfter(LocalDate.now())) {
            throw new CustomException("The provided date cannot be in the future.");
        }
        return getFixturesByAPI(date, status);
    }

    private List<Fixture> getFixturesByAPI(String date, String status) {
        // Set up the query parameters
        Map<String, String> params = new HashMap<>();
        params.put("date", date);
        params.put("timezone", "Asia/Ho_Chi_Minh");
        // Make a synchronous API call
        String response = footballApiService.callApi("fixtures", params);

        try {
            JsonNode jsonNode = objectMapper.readTree(response);

            // Filter leagues based on the specified IDs and status
            List<Integer> leagueIds = List.of(39, 140, 78, 135, 61, 2, 3, 848, 556, 45);
            JsonNode responseNodes = jsonNode.path("response");

            List<Fixture> fixtures = new ArrayList<>();

            for (JsonNode responseNode : responseNodes) {
                JsonNode leagueNode = responseNode.path("league");
                JsonNode fixtureNode = responseNode.path("fixture");
                JsonNode statusNode = fixtureNode.path("status");

                // Check if league ID is in the desired list and status is matched
                int leagueId = leagueNode.path("id").asInt();
                String statusFixture = statusNode.path("short").asText();

                if (leagueIds.contains(leagueId) &&
                        ((status == null || status.isBlank()) || statusFixture.equals(status))) {
                    // Prepare the result structure
                    JsonNode teamsNode = responseNode.path("teams");
                    JsonNode homeTeamNode = teamsNode.path("home");
                    JsonNode awayTeamNode = teamsNode.path("away");
                    int fixtureId = fixtureNode.path("id").asInt();
                    // Convert to java.util.Date
                    Date timeStart = getDate(fixtureNode.path("date").asText());
                    List<Bookmaker> bookmakers = oddsService.getOddsWithFixtureId(fixtureId);
                    String oddHome = "";
                    String oddAway = "";
                    if(!CollectionUtils.isEmpty(bookmakers)){
                        Optional<Bet> betHomeAwayOptional = bookmakers.get(0).getBets().stream()
                                .filter(bet -> bet.getName().equals("Home/Away")).findFirst();
                        if (betHomeAwayOptional.isPresent()) {
                            List<BetValue> values = betHomeAwayOptional.get().getValues();
                            if (values != null && values.size() >= 2) {
                                oddHome = values.get(0).getOdd() != null ? values.get(0).getOdd() : "";
                                oddAway = values.get(1).getOdd() != null ? values.get(1).getOdd() : "";
                            }
                        }
                    }

                    // Extract venue and referee details
                    JsonNode venueNode = fixtureNode.path("venue");
                    Integer venueId = venueNode.path("id").asInt();
                    String venueName = venueNode.path("name").asText();
                    String venueCity = venueNode.path("city").asText();
                    String refereeName = fixtureNode.path("referee").asText();
                    Fixture fixture = new Fixture(
                            fixtureId,
                            fixtureNode.path("timezone").asText(),
                            statusFixture,
                            timeStart,
                            formatDateToString(timeStart),
                            leagueId,
                            leagueNode.path("name").asText(),
                            leagueNode.path("logo").asText(),
                            leagueNode.path("country").asText(), homeTeamNode.path("id").asInt(),
                            homeTeamNode.path("name").asText(),
                            homeTeamNode.path("logo").asText(), awayTeamNode.path("id").asInt(),
                            awayTeamNode.path("name").asText(),
                            awayTeamNode.path("logo").asText(),
                            venueId, venueName, venueCity, refereeName,
                            oddHome, oddAway, null
                    );

                    if ("FT".equals(statusFixture)) {
                        JsonNode scoreNode = responseNode.path("goals");
                        String homeScore = scoreNode.path("home").asText();
                        String awayScore = scoreNode.path("away").asText();
                        fixture.setScoreAway(awayScore);
                        fixture.setScoreHome(homeScore);
                    }

                    fixtures.add(fixture);
                }
            }

            return fixtureRepository.saveAllAndFlush(fixtures);
        } catch (Exception e) {
            throw new RuntimeException("Error processing fixtures response", e);
        }
    }

    @Override
    public List<Fixture> getListHeadToHead(Integer fixtureId) {
        Fixture fixtureByFixtureId = getFixtureById(fixtureId);
        int idHome = fixtureByFixtureId.getIdHome();
        int idAway = fixtureByFixtureId.getIdAway();
        Optional<List<Fixture>> fixturesH2hOptional =
                fixtureRepository.findByIdHomeAndIdAwayAndParentFixtureIdAndStatusAndParentFixtureIdNotNull(idHome, idAway, fixtureId, "FT");

        if (fixturesH2hOptional.isPresent() && !CollectionUtils.isEmpty(fixturesH2hOptional.get())) {
            return fixturesH2hOptional.get(); // Return from DB
        }

        fixtureRepository.deleteAllByIdHomeAndIdAwayAndStatusAndParentFixtureIdNotNull(idHome,
                idAway, "FT");
        Map<String, String> params = new HashMap<>();
        params.put("h2h", idHome + "-" + idAway);
        params.put("status", "FT");
        params.put("timezone", "Asia/Ho_Chi_Minh");

        // Call the API and block to get the result synchronously
        String response = footballApiService.callApi("fixtures/headtohead", params);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(response);

            // Extract the list of fixtures from the response
            JsonNode fixturesNode = jsonNode.path("response");
            List<Fixture> fixtures = new ArrayList<>();

            if (fixturesNode.isArray()) {
                for (JsonNode fixtureNode : fixturesNode) {
                    // Extract common nodes
                    JsonNode fixture = fixtureNode.path("fixture");
                    int currentFixtureId = fixture.path("id").asInt();
                    if(currentFixtureId == fixtureId){
                        continue;
                    }
                    JsonNode venue = fixture.path("venue");
                    JsonNode league = fixtureNode.path("league");
                    JsonNode teams = fixtureNode.path("teams");
                    JsonNode goals = fixtureNode.path("goals");

                    // Map JSON data to the Fixture entity
                    Fixture fixtureEntity = new Fixture(
                            currentFixtureId,
                            fixture.path("timezone").asText(),
                            fixture.path("status").path("long").asText(),
                            new Date(fixture.path("timestamp").asLong() * 1000), // Convert timestamp to Date
                            fixture.path("date").asText(),
                            league.path("id").asInt(),
                            league.path("name").asText(),
                            league.path("logo").asText(),
                            league.path("country").asText(),
                            teams.path("home").path("id").asInt(),
                            teams.path("home").path("name").asText(),
                            teams.path("home").path("logo").asText(),
                            teams.path("away").path("id").asInt(),
                            teams.path("away").path("name").asText(),
                            teams.path("away").path("logo").asText(),
                            goals.path("home").asText(null),
                            goals.path("away").asText(null),
                            venue.path("id").isNull() ? null : venue.path("id").asInt(),
                            venue.path("name").asText(null),
                            venue.path("city").asText(null),
                            fixture.path("referee").asText(null),
                            fixtureId
                    );

                    // Add the fixture to the list
                    fixtures.add(fixtureEntity);
                }
            }

            fixtures.sort((f1, f2) -> f2.getTimeStart().compareTo(f1.getTimeStart()));

            // Return the top 5 most recent matches
            return fixtureRepository.saveAllAndFlush(fixtures.stream().limit(5).toList());
        } catch (Exception e) {
            throw new RuntimeException("Error processing head-to-head response", e);
        }
    }

    @Override
    public Fixture getFixtureById(Integer id) {
        Optional<Fixture> fixtureOptional =
                fixtureRepository.findById(id);

        if (fixtureOptional.isPresent() && !ObjectUtils.isEmpty(fixtureOptional)) {
            return fixtureOptional.get(); // Return from DB
        }
        return getFixtureByIdFromAPI(id, true);
    }

    @Override
    public Fixture getFixtureByIdFromAPI(Integer id, boolean odds) {
        // Set up the query parameters
        Map<String, String> params = new HashMap<>();
        params.put("id", String.valueOf(id));
        params.put("timezone", "Asia/Ho_Chi_Minh");

        // Make a synchronous API call
        String response = footballApiService.callApi("fixtures", params);

        try {
            JsonNode jsonNode = objectMapper.readTree(response);

            // Filter leagues based on the specified IDs and status
            JsonNode responseNodes = jsonNode.path("response");

            List<Fixture> fixtures = new ArrayList<>();

            for (JsonNode responseNode : responseNodes) {
                JsonNode leagueNode = responseNode.path("league");
                JsonNode fixtureNode = responseNode.path("fixture");
                JsonNode statusNode = fixtureNode.path("status");

                // Check if league ID is in the desired list and status is matched
                int leagueId = leagueNode.path("id").asInt();
                String statusFixture = statusNode.path("short").asText();

                // Prepare the result structure
                JsonNode teamsNode = responseNode.path("teams");
                JsonNode homeTeamNode = teamsNode.path("home");
                JsonNode awayTeamNode = teamsNode.path("away");
                // Convert to java.util.Date
                Date timeStart = getDate(fixtureNode.path("date").asText());

                String oddHome = "";
                String oddAway = "";
                if (odds) {
                    List<Bookmaker> bookmakers = oddsService.getOddsWithFixtureId(id);
                    if (!CollectionUtils.isEmpty(bookmakers)) {
                        Optional<Bet> betHomeAwayOptional = bookmakers.get(0).getBets().stream()
                                .filter(bet -> bet.getName().equals("Home/Away")).findFirst();
                        if (betHomeAwayOptional.isPresent()) {
                            List<BetValue> values = betHomeAwayOptional.get().getValues();
                            if (values != null && values.size() >= 2) {
                                oddHome = values.get(0).getOdd() != null ? values.get(0).getOdd() : "";
                                oddAway = values.get(1).getOdd() != null ? values.get(1).getOdd() : "";
                            }
                        }
                    }
                }
                // Extract venue and referee details
                JsonNode venueNode = fixtureNode.path("venue");
                Integer venueId = venueNode.path("id").asInt();
                String venueName = venueNode.path("name").asText();
                String venueCity = venueNode.path("city").asText();
                String refereeName = fixtureNode.path("referee").asText();
                Fixture fixture = new Fixture(
                        id,
                        fixtureNode.path("timezone").asText(),
                        statusFixture,
                        timeStart,
                        formatDateToString(timeStart),
                        leagueId,
                        leagueNode.path("name").asText(),
                        leagueNode.path("logo").asText(),
                        leagueNode.path("country").asText(), homeTeamNode.path("id").asInt(),
                        homeTeamNode.path("name").asText(),
                        homeTeamNode.path("logo").asText(), awayTeamNode.path("id").asInt(),
                        awayTeamNode.path("name").asText(),
                        awayTeamNode.path("logo").asText(),
                        venueId, venueName, venueCity, refereeName,
                        oddHome, oddAway, null
                );

                if ("FT".equals(statusFixture)) {
                    JsonNode scoreNode = responseNode.path("goals");
                    String homeScore = scoreNode.path("home").asText();
                    String awayScore = scoreNode.path("away").asText();
                    fixture.setScoreAway(awayScore);
                    fixture.setScoreHome(homeScore);
                }

                fixtures.add(fixture);
                break;
            }
            if (CollectionUtils.isEmpty(fixtures)) {
                log.warn("No fixtures with id: {}", id);
                return null;
            }
            return fixtureRepository.saveAllAndFlush(fixtures).get(0);
        } catch (Exception e) {
            throw new RuntimeException("Error processing fixtures response", e);
        }
    }
}