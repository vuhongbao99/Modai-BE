package football.information.modai.controller;

import football.information.modai.model.League;
import football.information.modai.service.LeagueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")

@RequestMapping("/api/v1/leagues")
public class LeagueController {
    private final LeagueService leagueService;

    public LeagueController(LeagueService leagueService) {
        this.leagueService = leagueService;
    }

    @GetMapping("/top5")
    public List<League> getTop5Leagues() {
        return leagueService.getTop5Leagues();
    }

    @GetMapping("/european")
    public List<League> getEuropeanLeagues() {
        return leagueService.getEuropeanLeagues();
    }
}