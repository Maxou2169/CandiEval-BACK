package tiw.candidatures.repositories;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import tiw.candidatures.models.Candidature;

import java.util.ArrayList;
import java.util.List;

public class CandidatureSpecification {

    public static Specification<Candidature> withFilters(
            Integer sessionId,
            Integer evaluateurId,
            String etat,
            String categorie,
            String search) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Session filter (required)
            if (sessionId != null) {
                predicates.add(criteriaBuilder.equal(root.get("session").get("id"), sessionId));
            }

            // Evaluateur filter
            if (evaluateurId != null) {
                predicates.add(criteriaBuilder.equal(root.get("evaluateur").get("id"), evaluateurId));
            }

            // Etat filter
            if (etat != null && !etat.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("etat"), etat));
            }

            // Categorie filter
            if (categorie != null && !categorie.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("categorie"), categorie));
            }

            // Search filter (search in candidat nom/prenom)
            if (search != null && !search.isEmpty()) {
                var candidatJoin = root.join("candidat", JoinType.LEFT);
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate nomPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(candidatJoin.get("nom")), searchPattern);
                Predicate prenomPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(candidatJoin.get("prenom")), searchPattern);
                predicates.add(criteriaBuilder.or(nomPredicate, prenomPredicate));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
