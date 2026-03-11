package football.information.modai.service;

import football.information.modai.model.Player;

import java.util.List;

public interface PlayerService {

    List<Player> getPlayersByTeam(int teamId);
}
