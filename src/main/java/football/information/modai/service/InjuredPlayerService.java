package football.information.modai.service;

import football.information.modai.model.InjuredPlayer;

import java.util.List;

public interface InjuredPlayerService {

    List<InjuredPlayer> getInjuredPlayersByFixture(int fixtureId);
}
