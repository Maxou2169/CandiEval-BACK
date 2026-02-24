package tiw.candidatures.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tiw.candidatures.models.SessionEvaluation;

import java.util.List;

public interface SessionEvaluationRepository extends JpaRepository<SessionEvaluation, Integer> {
    boolean existsByAnnee(Integer annee);

    List<SessionEvaluation> findByEvaluateursId(Integer userId);
}
