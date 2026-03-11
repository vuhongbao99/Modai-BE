package football.information.modai.repository;

import football.information.modai.model.Standing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StandingRepository extends JpaRepository<Standing, Long> {
    Optional<List<Standing>> findByLeagueIdAndSeason(Integer leagueId, String season);
}
