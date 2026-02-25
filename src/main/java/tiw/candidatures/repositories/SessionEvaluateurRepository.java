package tiw.candidatures.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tiw.candidatures.models.SessionEvaluateur;
import tiw.candidatures.models.SessionEvaluateurId;

public interface SessionEvaluateurRepository extends JpaRepository<SessionEvaluateur, SessionEvaluateurId> {

    @Modifying
    @Query(value = "DELETE FROM session_evaluateur WHERE user_id = :userId", nativeQuery = true)
    void deleteByUserId(@Param("userId") Integer userId);
}

