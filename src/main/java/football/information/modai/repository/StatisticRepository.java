package football.information.modai.repository;

import football.information.modai.model.Statistic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface StatisticRepository extends JpaRepository<Statistic, Long> {
    Optional<Statistic> findByFixtureId(Integer fixtureId);
}
