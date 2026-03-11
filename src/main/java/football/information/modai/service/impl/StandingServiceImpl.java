package football.information.modai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import football.information.modai.model.Standing;
import football.information.modai.repository.StandingRepository;
import football.information.modai.service.FootballApiService;
import football.information.modai.service.StandingService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static football.information.modai.util.JsonUtil.safeGet;
import static football.information.modai.util.JsonUtil.safeGetWithChild;

@Service
public class StandingServiceImpl implements StandingService {

    private final FootballApiService footballApiService;
    private final ObjectMapper objectMapper;
    private final StandingRepository standingRepository;

    public StandingServiceImpl(FootballApiService footballApiService, StandingRepository standingRepository) {
        this.footballApiService = footballApiService;
        this.standingRepository = standingRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Fetches standing of particular league and season with the Football API.
     *
     * @return A List<TeamStanding>  containing the standing of league in JSON format
     */
    public List<Standing> getStandings(Integer leagueId, String season) {
        Optional<List<Standing>> teamStandingsOptional = standingRepository.findByLeagueIdAndSeason(leagueId, season);

        if (teamStandingsOptional.isPresent() && !CollectionUtils.isEmpty(teamStandingsOptional.get())) {
            return teamStandingsOptional.get(); // Return from DB
        }

        Map<String, String> params = new HashMap<>();
        params.put("league", String.valueOf(leagueId));
        params.put("season", season);

        // Call the API synchronously
        String response;
        try {
            response = footballApiService.callApi("standings", params);
        } catch (Exception e) {
            throw new RuntimeException("Error calling API for standings", e);
        }

        List<Standing> teams = new ArrayList<>();

        try {
            JsonNode jsonNode = objectMapper.readTree(response);

            // Extracting team data from the response
            JsonNode leagueNode = safeGetWithChild(jsonNode, "response", "league", 0);
            JsonNode standings = safeGet(leagueNode, "standings", 0);

            for (JsonNode teamNode : standings) {
                JsonNode teamInfo = teamNode.path("team");
                JsonNode allStats = teamNode.path("all");

                teams.add(new Standing(
                        leagueId,
                        teamInfo.path("id").asInt(),
                        teamNode.path("rank").asInt(),
                        teamInfo.path("name").asText(),
                        teamInfo.path("logo").asText(),
                        allStats.path("played").asInt(),
                        allStats.path("win").asInt(),
                        allStats.path("lose").asInt(),
                        allStats.path("draw").asInt(),
                        allStats.path("goals").path("for").asInt(),
                        allStats.path("goals").path("against").asInt(),
                        allStats.path("goals").path("for").asInt() - allStats.path("goals").path("against").asInt(),
                        teamNode.path("points").asInt(),
                        season
                ));
            }

            // Sort teams by rank
            teams.sort(Comparator.comparingInt(Standing::getRank));

        } catch (Exception e) {
            throw new RuntimeException("Error processing standings response", e);
        }

        return standingRepository.saveAllAndFlush(teams); // Return the list of team standings
    }
}
