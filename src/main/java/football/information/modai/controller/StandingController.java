package football.information.modai.controller;

import football.information.modai.model.Standing;
import football.information.modai.service.StandingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/standings")
public class StandingController {
    private final StandingService standingService;

    public StandingController(StandingService standingService) {
        this.standingService = standingService;
    }

    @GetMapping("/{leagueId}")
    public List<Standing> getStandings(@PathVariable Integer leagueId, @RequestParam String season) {
        return standingService.getStandings(leagueId, season);
    }
}
