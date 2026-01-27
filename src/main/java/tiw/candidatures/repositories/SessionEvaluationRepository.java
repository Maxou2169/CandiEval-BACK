package tiw.candidatures.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tiw.candidatures.models.SessionEvaluation;

public interface SessionEvaluationRepository extends JpaRepository<SessionEvaluation, Integer> {
    boolean existsByAnnee(Integer annee);
}
