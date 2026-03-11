package football.information.modai.controller;

import football.information.modai.model.Statistic;
import football.information.modai.service.StatisticService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/statistics")
public class StatisticController {
    private final StatisticService statisticService;

    public StatisticController(StatisticService statisticService) {
        this.statisticService = statisticService;
    }

    @GetMapping("/{fixtureId}")
    public ResponseEntity<?> getStatisticByFixtureId(@PathVariable Integer fixtureId) {
        try {
            Statistic statistic = statisticService.getStatisticByFixtureId(fixtureId);

            if (ObjectUtils.isEmpty(statistic)) {
                return ResponseEntity.noContent().build(); // Return 204 if there are no upcoming fixtures
            }

            return ResponseEntity.ok(statistic); // Return 200 OK with the list of fixtures
        } catch (Exception e) {
            // Create an error response object with the error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
