package tiw.candidatures.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tiw.candidatures.models.SessionEvaluateur;
import tiw.candidatures.models.SessionEvaluateurId;

public interface SessionEvaluateurRepository extends JpaRepository<SessionEvaluateur, SessionEvaluateurId> {
}

