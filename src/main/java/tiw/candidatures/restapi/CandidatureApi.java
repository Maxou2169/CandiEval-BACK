package tiw.candidatures.restapi;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.dto.*;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.CandidatureService;

@RestController
@RequestMapping("/api/candidatures")
@RequiredArgsConstructor
@Tag(name = "Candidatures", description = "API de gestion des candidatures")
public class CandidatureApi {

    private final CandidatureService candidatureService;
    private final UtilisateurRepository utilisateurRepository;

    @Operation(summary = "Liste des candidatures d'une session",
            description = "Retourne la liste paginée des candidatures avec filtres optionnels")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<CandidaturePageResponse> getCandidatures(
            @Parameter(description = "ID de la session") @PathVariable Integer sessionId,
            @Parameter(description = "ID de l'évaluateur (filtre, ignoré pour les évaluateurs non-responsables)") @RequestParam(required = false) Integer evaluateurId,
            @Parameter(description = "État de la candidature (EN_ATTENTE, EN_COURS, CATEGORISEE, EVALUEE)") @RequestParam(required = false) String etat,
            @Parameter(description = "Catégorie (OUI_PLUS_PLUS, OUI, PEUT_ETRE, NON)") @RequestParam(required = false) String categorie,
            @Parameter(description = "Recherche sur nom/prénom du candidat") @RequestParam(required = false) String search,
            @Parameter(description = "Numéro de page (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page") @RequestParam(defaultValue = "10") int size) {

        // Les évaluateurs ne voient que leurs propres candidatures
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isResponsable = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_RESPONSABLE"));

        Integer effectiveEvaluateurId = evaluateurId;
        if (!isResponsable) {
            Utilisateur currentUser = getCurrentUser();
            effectiveEvaluateurId = currentUser.getId();
        }

        CandidaturePageResponse response = candidatureService.getCandidatures(
                sessionId, effectiveEvaluateurId, etat, categorie, search, page, size);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Mes candidatures assignées",
            description = "Retourne les candidatures assignées à l'évaluateur connecté")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé - réservé aux évaluateurs")
    })
    @PreAuthorize("hasRole('ROLE_EVALUATEUR')")
    @GetMapping("/session/{sessionId}/my")
    public ResponseEntity<CandidaturePageResponse> getMyCandidatures(
            @Parameter(description = "ID de la session") @PathVariable Integer sessionId,
            @Parameter(description = "Numéro de page (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page") @RequestParam(defaultValue = "10") int size) {

        Utilisateur currentUser = getCurrentUser();
        CandidaturePageResponse response = candidatureService.getMyCandidatures(
                sessionId, currentUser.getId(), page, size);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Détails d'une candidature",
            description = "Retourne les détails complets d'une candidature avec toutes les annotations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Détails récupérés avec succès"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "404", description = "Candidature non trouvée")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @GetMapping("/{candidatureId}")
    public ResponseEntity<CandidatureDetailResponse> getCandidatureDetail(
            @Parameter(description = "ID de la candidature") @PathVariable Integer candidatureId,
            @Parameter(description = "ID de la session (pour navigation)") @RequestParam(required = false) Integer sessionId) {

        CandidatureDetailResponse response = candidatureService.getCandidatureDetail(candidatureId, sessionId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Sauvegarder les annotations",
            description = "Met à jour les annotations d'une candidature (sauvegarde automatique)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Annotations sauvegardées"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "404", description = "Candidature non trouvée")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @PutMapping("/{candidatureId}/annotations")
    public ResponseEntity<CandidatureDetailResponse> saveAnnotations(
            @Parameter(description = "ID de la candidature") @PathVariable Integer candidatureId,
            @RequestBody AnnotationsRequest request) {

        CandidatureDetailResponse response = candidatureService.saveAnnotations(candidatureId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Catégoriser une candidature",
            description = "Définit la catégorie d'une candidature (OUI++, OUI, PEUT-ÊTRE, NON)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Candidature catégorisée"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "404", description = "Candidature non trouvée")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @PutMapping("/{candidatureId}/categorize")
    public ResponseEntity<CandidatureDetailResponse> categorize(
            @Parameter(description = "ID de la candidature") @PathVariable Integer candidatureId,
            @Valid @RequestBody CategorizeRequest request) {

        CandidatureDetailResponse response = candidatureService.categorize(candidatureId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Transférer une candidature",
            description = "Transfère une candidature à un autre évaluateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Candidature transférée"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "404", description = "Candidature ou évaluateur non trouvé")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @PutMapping("/{candidatureId}/transfer")
    public ResponseEntity<CandidatureDetailResponse> transfer(
            @Parameter(description = "ID de la candidature") @PathVariable Integer candidatureId,
            @Valid @RequestBody TransferRequest request) {

        CandidatureDetailResponse response = candidatureService.transfer(candidatureId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Décision finale",
            description = "Accepte ou refuse définitivement une candidature (Responsable uniquement)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Décision enregistrée"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé - réservé au responsable"),
            @ApiResponse(responseCode = "404", description = "Candidature non trouvée")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @PutMapping("/{candidatureId}/decision")
    public ResponseEntity<CandidatureDetailResponse> decide(
            @Parameter(description = "ID de la candidature") @PathVariable Integer candidatureId,
            @Valid @RequestBody DecisionRequest request) {

        CandidatureDetailResponse response = candidatureService.decide(candidatureId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Catégoriser plusieurs candidatures",
            description = "Applique une catégorie à une liste de candidatures en une seule opération")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Catégorisation effectuée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @PutMapping("/bulk-categorize")
    public ResponseEntity<BulkCategorizeResponse> bulkCategorize(
            @Valid @RequestBody BulkCategorizeRequest request) {
        BulkCategorizeResponse response = candidatureService.bulkCategorize(request);
        return ResponseEntity.ok(response);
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
