package tiw.candidatures.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tiw.candidatures.models.Candidat;

@Repository
public interface CandidatRepository extends JpaRepository<Candidat, Integer> {
}
