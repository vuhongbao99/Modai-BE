package football.information.modai.controller;

import football.information.modai.model.InjuredPlayer;
import football.information.modai.service.InjuredPlayerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/injuries")
public class InjuredPlayerController {
    private final InjuredPlayerService injuredPlayerService;

    public InjuredPlayerController(InjuredPlayerService injuredPlayerService) {
        this.injuredPlayerService = injuredPlayerService;
    }

    @GetMapping("/{fixtureId}")
    public ResponseEntity<?> getInjuredPlayersByFixture(@PathVariable Integer fixtureId) {
        try {
            List<InjuredPlayer> injuredPlayers = injuredPlayerService.getInjuredPlayersByFixture(fixtureId);

            if (injuredPlayers.isEmpty()) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no injuredPlayers
            }

            return ResponseEntity.ok(injuredPlayers); // Return 200 OK with the list of injuredPlayers
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
