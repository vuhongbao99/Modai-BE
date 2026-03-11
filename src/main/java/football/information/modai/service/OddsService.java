package football.information.modai.service;

import football.information.modai.model.bet.Bookmaker;

import java.util.List;

public interface OddsService {

    List<Bookmaker> getOddsWithFixtureId(int fixtureId);
}
