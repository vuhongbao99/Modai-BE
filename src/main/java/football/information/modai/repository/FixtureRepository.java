package football.information.modai.repository;

import football.information.modai.model.Fixture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface FixtureRepository extends JpaRepository<Fixture, Integer> {
    Optional<List<Fixture>> findByDateAndStatus(String date, String status);

    Optional<List<Fixture>> findByDate(String date);

    Optional<List<Fixture>> findByStatus(String status);

    Optional<List<Fixture>> findByIdHomeAndIdAwayAndParentFixtureIdAndStatusAndParentFixtureIdNotNull(int idHome, int idAway, Integer parentFixtureId, String status);

    void deleteAllByIdHomeAndIdAwayAndStatusAndParentFixtureIdNotNull(int idHome, int idAway, String status);
}
