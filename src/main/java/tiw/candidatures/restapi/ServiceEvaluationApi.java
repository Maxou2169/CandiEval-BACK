package tiw.candidatures.restapi;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.dto.AddEvaluateurRequest;
import tiw.candidatures.dto.SessionEvaluationResponse;
import tiw.candidatures.dto.SessionEvaluationRequest;
import tiw.candidatures.models.SessionEvaluation;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.SessionEvaluateurService;
import tiw.candidatures.services.SessionEvaluationService;

@RestController
@RequestMapping("/api/session-evaluation")
public class ServiceEvaluationApi {

    private final SessionEvaluationService sessionEvaluationService;
    private final UtilisateurRepository utilisateurRepository;
    private final SessionEvaluateurService sessionEvaluateurService;

    public ServiceEvaluationApi(SessionEvaluationService sessionEvaluationService, UtilisateurRepository utilisateurRepository, SessionEvaluateurService sessionEvaluateurService) {
        this.sessionEvaluationService = sessionEvaluationService;
        this.utilisateurRepository = utilisateurRepository;
        this.sessionEvaluateurService = sessionEvaluateurService;
    }

    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @PostMapping("/createSession")
    public SessionEvaluationResponse createSession(@RequestBody SessionEvaluationRequest sessionRequest) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }

        Utilisateur responsable = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));

        SessionEvaluation session = new SessionEvaluation();
        session.setNom(sessionRequest.getNom());
        session.setPlacesDisponibles(sessionRequest.getPlacesDisponibles());
        session.setAnnee(sessionRequest.getAnnee());
        session.setStatut(sessionRequest.getStatut());
        session.setType(sessionRequest.getType());
        session.setDateLimite(sessionRequest.getDateLimite());

        SessionEvaluation createdSession = sessionEvaluationService.createSession(session, responsable.getId());
        return new SessionEvaluationResponse(createdSession);
    }

    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @PostMapping("/addEvaluateur")
    public ResponseEntity<Void> addEvaluateurToSession(@RequestBody AddEvaluateurRequest sessionRequest) {
        boolean success = sessionEvaluateurService.addEvaluateurToSession(sessionRequest.getSessionId(), sessionRequest.getUserId());
        if (!success) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().build();
    }
}
