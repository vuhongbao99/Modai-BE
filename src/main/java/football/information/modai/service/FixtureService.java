package football.information.modai.service;

import football.information.modai.model.Fixture;

import java.util.List;

public interface FixtureService {

    List<Fixture> getFixtures(String date);

    List<Fixture> getUpcomingFixtures(String date);

    List<Fixture> getCompletedFixtures(String date);

    List<Fixture> getListHeadToHead(Integer fixtureId);

    Fixture getFixtureById(Integer id);

    Fixture getFixtureByIdFromAPI(Integer id, boolean odds);
}
