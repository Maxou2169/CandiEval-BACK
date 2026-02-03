package tiw.candidatures.services.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.models.SessionEvaluation;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.SessionEvaluationRepository;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.SessionEvaluationService;
import tiw.candidatures.services.SessionEvaluateurService;

@Service
public class SessionEvaluationServiceImp implements SessionEvaluationService {

    private final UtilisateurRepository utilisateurRepository;
    private final SessionEvaluationRepository sessionEvaluationRepository;
    private final SessionEvaluateurService sessionEvaluateurService;

    public SessionEvaluationServiceImp(UtilisateurRepository utilisateurRepository, SessionEvaluationRepository sessionEvaluationRepository, SessionEvaluateurService sessionEvaluateurService) {
        this.utilisateurRepository = utilisateurRepository;
        this.sessionEvaluationRepository = sessionEvaluationRepository;
        this.sessionEvaluateurService = sessionEvaluateurService;
    }

    public SessionEvaluation createSession(SessionEvaluation session, Integer idResponsable) {

        Utilisateur responsable = utilisateurRepository.findById(idResponsable)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (sessionEvaluationRepository.existsByAnnee(session.getAnnee())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Une session existe déjà pour l'année " + session.getAnnee()
            );
        }

        session.setResponsable(responsable);
        SessionEvaluation savedSession = sessionEvaluationRepository.save(session);

        sessionEvaluateurService.addEvaluateurToSession(savedSession.getId(), idResponsable);

        return savedSession;
    }


}
