package football.information.modai.controller;

import football.information.modai.model.bet.Bookmaker;
import football.information.modai.service.OddsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/odds")
public class OddsController {
    private final OddsService oddsService;

    public OddsController(OddsService oddsService) {
        this.oddsService = oddsService;
    }

    @GetMapping("/{fixtureId}")
    public ResponseEntity<?> getInjuredPlayersByFixture(@PathVariable Integer fixtureId) {
        try {
            List<Bookmaker> bookmakers = oddsService.getOddsWithFixtureId(fixtureId);

            if (bookmakers.isEmpty()) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no bookmakers
            }

            return ResponseEntity.ok(bookmakers); // Return 200 OK with the list of bookmakers
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
