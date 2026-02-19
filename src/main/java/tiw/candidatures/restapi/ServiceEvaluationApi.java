package tiw.candidatures.restapi;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.dto.AddEvaluateurRequest;
import tiw.candidatures.dto.MotifResponse;
import tiw.candidatures.dto.SessionEvaluationResponse;
import tiw.candidatures.dto.SessionEvaluationRequest;
import tiw.candidatures.models.SessionEvaluation;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.SessionEvaluationRepository;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.MotifService;
import tiw.candidatures.services.SessionEvaluateurService;
import tiw.candidatures.services.SessionEvaluationService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/session-evaluation")
@Tag(name = "Sessions", description = "API de gestion des sessions d'évaluation")
public class ServiceEvaluationApi {

    private final SessionEvaluationService sessionEvaluationService;
    private final SessionEvaluationRepository sessionEvaluationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final SessionEvaluateurService sessionEvaluateurService;
    private final MotifService motifService;

    public ServiceEvaluationApi(SessionEvaluationService sessionEvaluationService,
                                SessionEvaluationRepository sessionEvaluationRepository,
                                UtilisateurRepository utilisateurRepository,
                                SessionEvaluateurService sessionEvaluateurService,
                                MotifService motifService) {
        this.sessionEvaluationService = sessionEvaluationService;
        this.sessionEvaluationRepository = sessionEvaluationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.sessionEvaluateurService = sessionEvaluateurService;
        this.motifService = motifService;
    }

    @Operation(summary = "Liste des sessions",
            description = "Retourne toutes les sessions pour le RESPONSABLE, ou uniquement les sessions affectées pour l'EVALUATEUR")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @GetMapping
    public ResponseEntity<List<SessionEvaluationResponse>> getAllSessions() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isResponsable = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_RESPONSABLE"));

        List<SessionEvaluationResponse> sessions;
        if (isResponsable) {
            sessions = sessionEvaluationRepository.findAll().stream()
                    .map(SessionEvaluationResponse::new)
                    .collect(Collectors.toList());
        } else {
            // L'évaluateur ne voit que ses sessions
            Utilisateur currentUser = getCurrentUser();
            sessions = sessionEvaluationRepository.findByEvaluateursId(currentUser.getId()).stream()
                    .map(SessionEvaluationResponse::new)
                    .collect(Collectors.toList());
        }
        return ResponseEntity.ok(sessions);
    }

    @Operation(summary = "Détail d'une session", description = "Retourne les détails d'une session par son identifiant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Session trouvée"),
            @ApiResponse(responseCode = "404", description = "Session non trouvée")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @GetMapping("/{id}")
    public ResponseEntity<SessionEvaluationResponse> getSessionById(
            @Parameter(description = "ID de la session") @PathVariable Integer id) {
        SessionEvaluation session = sessionEvaluationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session non trouvée: " + id));
        return ResponseEntity.ok(new SessionEvaluationResponse(session));
    }

    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @PostMapping("/createSession")
    public SessionEvaluationResponse createSession(@RequestBody SessionEvaluationRequest sessionRequest) {
        Utilisateur responsable = getCurrentUser();

        SessionEvaluation session = new SessionEvaluation();
        session.setNom(sessionRequest.getNom());
        session.setPlacesDisponibles(sessionRequest.getPlacesDisponibles());
        session.setAnnee(sessionRequest.getAnnee());
        session.setStatut(sessionRequest.getStatut());
        session.setType(sessionRequest.getType());
        session.setDateLimite(sessionRequest.getDateLimite());

        SessionEvaluation createdSession = sessionEvaluationService.createSession(session, responsable.getId());

        // Affecter les motifs choisis à la création
        if (sessionRequest.getMotifIds() != null && !sessionRequest.getMotifIds().isEmpty()) {
            for (Integer motifId : sessionRequest.getMotifIds()) {
                motifService.addMotifToSession(createdSession.getId(), motifId);
            }
        }

        // Recharger la session pour avoir les motifs dans la réponse
        return new SessionEvaluationResponse(
                sessionEvaluationRepository.findById(createdSession.getId()).get()
        );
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

    // --- Gestion des motifs de refus d'une session ---

    @Operation(summary = "Motifs de refus d'une session", description = "Retourne les motifs de refus affectés à une session")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @GetMapping("/{sessionId}/motifs")
    public ResponseEntity<List<MotifResponse>> getMotifsForSession(
            @Parameter(description = "ID de la session") @PathVariable Integer sessionId) {
        return ResponseEntity.ok(motifService.getMotifsForSession(sessionId));
    }

    @Operation(summary = "Affecter un motif à une session", description = "Ajoute un motif de refus à une session (RESPONSABLE uniquement)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Motif affecté"),
            @ApiResponse(responseCode = "404", description = "Session ou motif non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @PostMapping("/{sessionId}/motifs/{motifId}")
    public ResponseEntity<Void> addMotifToSession(
            @Parameter(description = "ID de la session") @PathVariable Integer sessionId,
            @Parameter(description = "ID du motif") @PathVariable Integer motifId) {
        motifService.addMotifToSession(sessionId, motifId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Retirer un motif d'une session", description = "Supprime l'affectation d'un motif de refus à une session (RESPONSABLE uniquement)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Motif retiré"),
            @ApiResponse(responseCode = "404", description = "Session ou motif non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @DeleteMapping("/{sessionId}/motifs/{motifId}")
    public ResponseEntity<Void> removeMotifFromSession(
            @Parameter(description = "ID de la session") @PathVariable Integer sessionId,
            @Parameter(description = "ID du motif") @PathVariable Integer motifId) {
        motifService.removeMotifFromSession(sessionId, motifId);
        return ResponseEntity.noContent().build();
    }

    private Utilisateur getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));
    }
}
