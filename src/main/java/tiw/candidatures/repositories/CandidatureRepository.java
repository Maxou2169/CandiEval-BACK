package tiw.candidatures.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tiw.candidatures.models.Candidature;

@Repository
public interface CandidatureRepository extends JpaRepository<Candidature, Integer>,
        JpaSpecificationExecutor<Candidature> {

    // Stats dashboard
    long countBySessionId(Integer sessionId);

    long countBySessionIdAndEtat(Integer sessionId, String etat);

    long countBySessionIdAndEvaluateurId(Integer sessionId, Integer evaluateurId);

    @Query("SELECT COUNT(c) FROM Candidature c WHERE c.session.id = :sessionId AND c.categorie IS NOT NULL")
    long countCategorizedBySessionId(@Param("sessionId") Integer sessionId);

    long countBySessionIdAndEvaluateurIdAndEtat(Integer sessionId, Integer evaluateurId, String etat);

    @Query("SELECT COUNT(c) FROM Candidature c WHERE c.session.id = :sessionId AND c.evaluateur.id = :evaluateurId AND c.categorie IS NOT NULL")
    long countCategorizedBySessionIdAndEvaluateurId(@Param("sessionId") Integer sessionId, @Param("evaluateurId") Integer evaluateurId);

    @Query("SELECT COUNT(c) FROM Candidature c WHERE c.session.id = :sessionId AND c.evaluateur.id = :evaluateurId AND c.etat <> 'EN_ATTENTE'")
    long countTreatedByEvaluateur(@Param("sessionId") Integer sessionId, @Param("evaluateurId") Integer evaluateurId);

    // Liste paginée
    Page<Candidature> findBySessionId(Integer sessionId, Pageable pageable);

    Page<Candidature> findBySessionIdAndEvaluateurId(Integer sessionId, Integer evaluateurId, Pageable pageable);

    // Navigation
    @Query("SELECT c.id FROM Candidature c WHERE c.session.id = :sessionId AND c.id < :currentId ORDER BY c.id DESC LIMIT 1")
    Integer findPreviousId(@Param("sessionId") Integer sessionId, @Param("currentId") Integer currentId);

    @Query("SELECT c.id FROM Candidature c WHERE c.session.id = :sessionId AND c.id > :currentId ORDER BY c.id ASC LIMIT 1")
    Integer findNextId(@Param("sessionId") Integer sessionId, @Param("currentId") Integer currentId);
}
