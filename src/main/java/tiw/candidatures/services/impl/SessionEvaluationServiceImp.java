package tiw.candidatures.services.impl;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tiw.candidatures.models.SessionEvaluation;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.SessionEvaluationRepository;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.SessionEvaluationService;

@Service
public class SessionEvaluationServiceImp implements SessionEvaluationService {

    private final UtilisateurRepository utilisateurRepository;
    private final SessionEvaluationRepository sessionEvaluationRepository;

    public SessionEvaluationServiceImp(UtilisateurRepository utilisateurRepository, SessionEvaluationRepository sessionEvaluationRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.sessionEvaluationRepository = sessionEvaluationRepository;
    }

    public SessionEvaluation createSession(SessionEvaluation session, Integer idResponsable) {

        Utilisateur responsable = utilisateurRepository.findById(idResponsable)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (sessionEvaluationRepository.existsByAnnee(session.getAnnee())) {
            throw new RuntimeException("Une session existe déjà pour l'année " + session.getAnnee());
        }

        session.setResponsable(responsable);
        return sessionEvaluationRepository.save(session);
    }


}
