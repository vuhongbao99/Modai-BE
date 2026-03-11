package football.information.modai.service;

import football.information.modai.model.League;

import java.util.List;

public interface LeagueService {
    List<League> getTop5Leagues();

    List<League> getEuropeanLeagues();
}
