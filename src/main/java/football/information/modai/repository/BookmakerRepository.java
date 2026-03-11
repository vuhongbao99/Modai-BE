package football.information.modai.repository;

import football.information.modai.model.bet.Bookmaker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface BookmakerRepository extends JpaRepository<Bookmaker, Long> {
    Optional<List<Bookmaker>> findByFixtureId(Integer fixtureId);
}
