package football.information.modai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import football.information.modai.model.Player;
import football.information.modai.repository.PlayerRepository;
import football.information.modai.service.FootballApiService;
import football.information.modai.service.PlayerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service
public class PlayerServiceImpl implements PlayerService {

    private final FootballApiService footballApiService;
    private final ObjectMapper objectMapper;
    private final PlayerRepository playerRepository;

    public PlayerServiceImpl(FootballApiService footballApiService, PlayerRepository playerRepository) {
        this.footballApiService = footballApiService;
        this.playerRepository = playerRepository;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<Player> getPlayersByTeam(int teamId) {

        Optional<List<Player>> playersOptional = playerRepository.findByTeamId(teamId);

        if (playersOptional.isPresent() && !CollectionUtils.isEmpty(playersOptional.get())) {
            return playersOptional.get(); // Return from DB
        }
        // Prepare your API call parameters
        Map<String, String> params = new HashMap<>();
        params.put("team", String.valueOf(teamId));

        // Make the API call (you should already have the method to do this)
        String response = footballApiService.callApi("players/squads", params);

        try {
            // Parse the JSON response
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode responseNode = jsonNode.path("response");
            // Check if responseNode is empty
            if (responseNode.isEmpty()) {
                log.info("No players found for the given team ID");
                return Collections.emptyList();
            }
            List<Player> players = new ArrayList<>();
            // Loop through each player in the response
            for (JsonNode playerNode : responseNode.get(0).path("players")) {
                // Extract player and team data
                int playerId = playerNode.path("id").asInt();
                String playerName = playerNode.path("name").asText();
                int playerAge = playerNode.path("age").asInt();
                int playerNumber = playerNode.path("number").asInt();
                String playerPosition = playerNode.path("position").asText();
                String playerPhoto = playerNode.path("photo").asText();

                // Extract team data
                JsonNode teamNode = responseNode.get(0).path("team");
                String teamName = teamNode.path("name").asText();
                String teamLogo = teamNode.path("logo").asText();

                // Create a Player entity and add it to the list
                Player player = new Player(playerId, playerName, playerAge, playerNumber, playerPosition, playerPhoto, teamId, teamName, teamLogo);
                players.add(player);
            }

            return playerRepository.saveAllAndFlush(players);
        } catch (Exception e) {
            throw new RuntimeException("Error processing players response", e);
        }
    }
}