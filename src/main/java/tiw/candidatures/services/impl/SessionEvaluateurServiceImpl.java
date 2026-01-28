package tiw.candidatures.services.impl;

import org.springframework.stereotype.Service;
import tiw.candidatures.models.SessionEvaluateur;
import tiw.candidatures.repositories.SessionEvaluateurRepository;
import tiw.candidatures.services.SessionEvaluateurService;

@Service
public class SessionEvaluateurServiceImpl implements SessionEvaluateurService {

    private final SessionEvaluateurRepository sessionEvaluateurRepository;

    public SessionEvaluateurServiceImpl(SessionEvaluateurRepository sessionEvaluateurRepository) {
        this.sessionEvaluateurRepository = sessionEvaluateurRepository;
    }

    @Override
    public boolean addEvaluateurToSession(Integer idSession, Integer idEvaluateur) {
        if (idSession == null || idEvaluateur == null) {
            return false;
        }
        try {
            SessionEvaluateur sessionEvaluateur = new SessionEvaluateur(idSession, idEvaluateur);
            sessionEvaluateurRepository.save(sessionEvaluateur);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
