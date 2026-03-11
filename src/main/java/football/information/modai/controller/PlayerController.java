package football.information.modai.controller;

import football.information.modai.model.Player;
import football.information.modai.service.PlayerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {
    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<?> getPlayersInTeam(@PathVariable Integer teamId) {
        try {
            List<Player> players = playerService.getPlayersByTeam(teamId);

            if (players.isEmpty()) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no upcoming fixtures
            }

            return ResponseEntity.ok(players); // Return 200 OK with the list of fixtures
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
