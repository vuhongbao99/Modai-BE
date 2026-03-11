package football.information.modai.repository;

import football.information.modai.model.AIAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface AIAnalysisRepository extends JpaRepository<AIAnalysis, Long> {
    Optional<AIAnalysis> findByFixtureId(Integer fixtureId);
}
