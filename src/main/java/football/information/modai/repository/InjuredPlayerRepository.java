package football.information.modai.repository;

import football.information.modai.model.InjuredPlayer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface InjuredPlayerRepository extends JpaRepository<InjuredPlayer, Long> {
    Optional<List<InjuredPlayer>> findByFixtureId(Integer fixtureId);
}
