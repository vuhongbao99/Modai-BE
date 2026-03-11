package football.information.modai.repository;

import football.information.modai.model.League;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface LeagueRepository extends JpaRepository<League, Long> {
    @Query("SELECT l FROM League l WHERE l.leagueId IN :ids")
    Optional<List<League>> findByIds(@Param("ids") List<Integer> ids);
}
