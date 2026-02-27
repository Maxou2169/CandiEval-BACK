package tiw.candidatures.restapi;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.dto.DashboardStatsResponse;
import tiw.candidatures.dto.EvaluateurWorkloadResponse;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.DashboardService;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "API du tableau de bord")
public class DashboardApi {

    private final DashboardService dashboardService;
    private final UtilisateurRepository utilisateurRepository;

    @Operation(summary = "Obtenir les statistiques du dashboard",
            description = "Retourne les statistiques globales pour le responsable, ou les stats personnelles pour l'évaluateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistiques récupérées avec succès"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "404", description = "Session non trouvée")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<DashboardStatsResponse> getDashboardStats(
            @Parameter(description = "ID de la session") @PathVariable Integer sessionId,
            @AuthenticationPrincipal UserDetails userDetails) {

        boolean isResponsable = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_RESPONSABLE"));

        if (isResponsable) {
            return ResponseEntity.ok(dashboardService.getDashboardStats(sessionId));
        }

        Utilisateur evaluateur = utilisateurRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));
        return ResponseEntity.ok(dashboardService.getDashboardStatsForEvaluateur(sessionId, evaluateur.getId()));
    }

    @Operation(summary = "Obtenir la charge de travail des évaluateurs",
            description = "Retourne la charge de travail de chaque évaluateur pour une session")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Charge de travail récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Accès refusé - réservé au responsable"),
            @ApiResponse(responseCode = "404", description = "Session non trouvée")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @GetMapping("/session/{sessionId}/evaluateurs")
    public ResponseEntity<List<EvaluateurWorkloadResponse>> getEvaluateursWorkload(
            @Parameter(description = "ID de la session") @PathVariable Integer sessionId) {
        List<EvaluateurWorkloadResponse> workload = dashboardService.getEvaluateursWorkload(sessionId);
        return ResponseEntity.ok(workload);
    }
}
