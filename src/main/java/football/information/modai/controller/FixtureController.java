package football.information.modai.controller;

import football.information.modai.model.Fixture;
import football.information.modai.service.FixtureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/v1/fixtures")
public class FixtureController {
    private final FixtureService fixtureService;

    public FixtureController(FixtureService fixtureService) {
        this.fixtureService = fixtureService;
    }


    @GetMapping()
    public ResponseEntity<?> getFixtures(@RequestParam("date") String date) {
        try {
            List<Fixture> fixtures = fixtureService.getFixtures(date);
            fixtures = fixtures.stream().sorted(Comparator.comparing(Fixture::getTimeStart)).toList();
            if (fixtures.isEmpty()) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no upcoming fixtures
            }

            return ResponseEntity.ok(fixtures); // Return 200 OK with the list of fixtures
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/completed")
    public ResponseEntity<?> getCompletedFixtures(@RequestParam("date") String date) {
        try {
            List<Fixture> fixtures = fixtureService.getCompletedFixtures(date);
            fixtures = fixtures.stream().sorted(Comparator.comparing(Fixture::getTimeStart)).toList();
            if (fixtures.isEmpty()) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no upcoming fixtures
            }

            return ResponseEntity.ok(fixtures); // Return 200 OK with the list of fixtures
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/upcoming")
    public ResponseEntity<?> getUpcomingFixtures(@RequestParam("date") String date) {
        try {
            List<Fixture> fixtures = fixtureService.getUpcomingFixtures(date);
            fixtures = fixtures.stream().sorted(Comparator.comparing(Fixture::getTimeStart)).toList();
            if (fixtures.isEmpty()) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no upcoming fixtures
            }

            return ResponseEntity.ok(fixtures); // Return 200 OK with the list of fixtures
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/h2h/{fixtureId}")
    public ResponseEntity<?> getFixturesH2h(@PathVariable Integer fixtureId) {
        try {

            List<Fixture> fixturesH2h = fixtureService.getListHeadToHead(fixtureId);
            fixturesH2h = fixturesH2h.stream().sorted(Comparator.comparing(Fixture::getTimeStart).reversed()).toList();
            if (CollectionUtils.isEmpty(fixturesH2h)) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no upcoming fixtures
            }
            return ResponseEntity.ok(fixturesH2h); // Return 200 OK with the list of fixtures
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFixtureById(@PathVariable("id") Integer id) {
        try {
            Fixture fixture = fixtureService.getFixtureById(id);

            if (ObjectUtils.isEmpty(fixture)) {
                return ResponseEntity.noContent().build(); // Return 204 if this is no fixture
            }

            return ResponseEntity.ok(fixture); // Return 200 OK with the fixture
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
