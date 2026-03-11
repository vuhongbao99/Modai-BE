package football.information.modai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import football.information.modai.model.InjuredPlayer;
import football.information.modai.repository.InjuredPlayerRepository;
import football.information.modai.service.InjuredPlayerService;
import football.information.modai.service.FootballApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service
public class InjuredPlayerServiceImpl implements InjuredPlayerService {

    private final FootballApiService footballApiService;
    private final ObjectMapper objectMapper;
    private final InjuredPlayerRepository injuredPlayerRepository;

    public InjuredPlayerServiceImpl(FootballApiService footballApiService, InjuredPlayerRepository injuredPlayerRepository) {
        this.footballApiService = footballApiService;
        this.injuredPlayerRepository = injuredPlayerRepository;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<InjuredPlayer> getInjuredPlayersByFixture(int fixtureId) {
        // Check the database first
        Optional<List<InjuredPlayer>> existingInjuredPlayers = injuredPlayerRepository.findByFixtureId(fixtureId);

        // If found, return the existing injuredPlayer
        if (existingInjuredPlayers.isPresent() && !CollectionUtils.isEmpty(existingInjuredPlayers.get())) {
            return existingInjuredPlayers.get();
        }

        // If not found, make the API call to fetch the injuredPlayer
        Map<String, String> params = new HashMap<>();
        params.put("fixture", String.valueOf(fixtureId));
        String response = footballApiService.callApi("injuries", params);

        try {
            // Parse the JSON response
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode responseNode = jsonNode.path("response");

            // Check if responseNode is empty
            if (responseNode.isEmpty()) {
                log.info("No injury players found for the given team ID");
                return Collections.emptyList();
            }
            List<InjuredPlayer> injuredPlayers = new ArrayList<>();
            for (JsonNode playerNode : responseNode) {
                JsonNode player = playerNode.get("player");
                JsonNode team = playerNode.get("team");
                JsonNode fixture = playerNode.get("fixture");

                // Filter by team ID
                InjuredPlayer injuredPlayer = new InjuredPlayer();
                injuredPlayer.setPlayerId(player.get("id").asInt());
                injuredPlayer.setName(player.get("name").asText());
                injuredPlayer.setTypeInjure(player.get("type").asText());
                injuredPlayer.setReasonInjure(player.get("reason").asText());
                injuredPlayer.setPhoto(player.get("photo").asText());
                injuredPlayer.setTeamId(team.get("id").asInt());
                injuredPlayer.setTeamName(team.get("name").asText());
                injuredPlayer.setTeamLogo(team.get("logo").asText());
                injuredPlayer.setFixtureId(fixture.get("id").asInt());

                injuredPlayers.add(injuredPlayer);
            }

            // Save the list of players to the database
            return injuredPlayerRepository.saveAllAndFlush(injuredPlayers);
        } catch (Exception e) {
            throw new RuntimeException("Error processing injuredPlayer response", e);
        }
    }
}