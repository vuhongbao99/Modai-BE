package football.information.modai.service;

import football.information.modai.model.Statistic;

public interface StatisticService {

    Statistic getStatisticByFixtureId(int fixtureId);
}
