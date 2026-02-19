package tiw.candidatures.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tiw.candidatures.models.Motif;

@Repository
public interface MotifRepository extends JpaRepository<Motif, Integer> {
}
