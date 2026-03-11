package football.information.modai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import football.information.modai.model.League;
import football.information.modai.repository.LeagueRepository;
import football.information.modai.service.FootballApiService;
import football.information.modai.service.LeagueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static football.information.modai.util.JsonUtil.safeGetWithChild;

@Service
public class LeagueServiceImpl implements LeagueService {
    private static final Logger logger = LoggerFactory.getLogger(LeagueService.class);

    private final FootballApiService footballApiService;
    private final ObjectMapper objectMapper;
    private final LeagueRepository leagueRepository;

    public LeagueServiceImpl(FootballApiService footballApiService, LeagueRepository leagueRepository) {
        this.footballApiService = footballApiService;
        this.leagueRepository = leagueRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Fetches the top 5 leagues using the Football API.
     *
     * @return A List<League> containing the top 5 leagues in JSON format
     */
    @Override
    public List<League> getTop5Leagues() {
        List<Integer> top5Ids = List.of(39, 140, 78, 135, 61, 307);
        // Create a list to hold the League objects
        return getLeaguesWithIds(top5Ids);
    }

    /**
     * Fetches 3 european leagues using the Football API.
     *
     * @return A List<League> containing the 3 european leagues in JSON format
     */
    @Override
    public List<League> getEuropeanLeagues() {
        List<Integer> europeanIds = List.of(2, 3, 848);
        // Return the collected list of leagues
        return getLeaguesWithIds(europeanIds);
    }

    private List<League> getLeaguesWithIds(List<Integer> ids) {
        logger.info("Fetching leagues for IDs: {}", ids);
        Optional<List<League>> leaguesOptional = leagueRepository.findByIds(ids);

        if (leaguesOptional.isPresent() && !CollectionUtils.isEmpty(leaguesOptional.get())) {
            logger.info("Leagues found in DB for IDs: {}", ids);
            return leaguesOptional.get(); // Return from DB
        }

        logger.info("No leagues found in DB. Fetching from API for IDs: {}", ids);
        // Create a list to hold the League objects
        List<League> leagueList = new ArrayList<>();

        // Iterate over the list of IDs
        for (Integer id : ids) {
            logger.debug("Fetching data from API for league ID: {}", id);
            Map<String, String> params = new HashMap<>();
            params.put("id", String.valueOf(id)); // Add the id parameter

            try {
                // Make a synchronous API call
                String responseBody = footballApiService.callApi("leagues", params);

                // Parse the response body
                JsonNode jsonNode = objectMapper.readTree(responseBody);
                JsonNode leagueData = safeGetWithChild(jsonNode, "response", "league", 0);
                JsonNode countryData = safeGetWithChild(jsonNode, "response", "country", 0);

                // Create a League object and add it to the list
                League league = new League(
                        leagueData.path("id").asInt(),
                        leagueData.path("name").asText(),
                        leagueData.path("logo").asText(),
                        countryData.path("name").asText()
                );

                leagueList.add(league); // Add the league to the list

            } catch (Exception e) {
                // Handle any exceptions that occur during the API call or response processing
                throw new RuntimeException("Error parsing response for league ID: " + id, e);
            }
        }

        return leagueRepository.saveAllAndFlush(leagueList); // Return the list of team standings
    }

}
