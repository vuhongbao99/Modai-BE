package football.information.modai.repository;

import football.information.modai.model.bet.Bet;
import org.springframework.data.jpa.repository.JpaRepository;


public interface BetRepository extends JpaRepository<Bet, Long> {
}
