package tiw.candidatures.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tiw.candidatures.models.Document;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Integer> {
}
