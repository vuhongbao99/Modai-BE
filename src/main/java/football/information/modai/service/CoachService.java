package football.information.modai.service;

import football.information.modai.model.Coach;

public interface CoachService {

    Coach getCoachByTeam(int teamId);
}
