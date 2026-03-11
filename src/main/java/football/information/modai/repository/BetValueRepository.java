package football.information.modai.repository;

import football.information.modai.model.bet.BetValue;
import org.springframework.data.jpa.repository.JpaRepository;


public interface BetValueRepository extends JpaRepository<BetValue, Long> {
}

