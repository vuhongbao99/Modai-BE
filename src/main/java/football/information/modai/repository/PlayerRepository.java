package football.information.modai.repository;

import football.information.modai.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface PlayerRepository extends JpaRepository<Player, Long> {
    Optional<List<Player>> findByTeamId(Integer teamId);
}
