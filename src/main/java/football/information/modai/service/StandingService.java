package football.information.modai.service;

import football.information.modai.model.Standing;

import java.util.List;

public interface StandingService {
    List<Standing> getStandings(Integer leagueId, String season);
}
