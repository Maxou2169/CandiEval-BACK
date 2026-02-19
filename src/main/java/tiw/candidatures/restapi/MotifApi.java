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
import org.springframework.web.bind.annotation.*;
import tiw.candidatures.dto.MotifRequest;
import tiw.candidatures.dto.MotifResponse;
import tiw.candidatures.services.MotifService;

import java.util.List;

@RestController
@RequestMapping("/api/motifs")
@RequiredArgsConstructor
@Tag(name = "Motifs", description = "API de gestion des motifs de refus")
public class MotifApi {

    private final MotifService motifService;

    @Operation(summary = "Liste de tous les motifs", description = "Retourne tous les motifs de refus disponibles")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @GetMapping
    public ResponseEntity<List<MotifResponse>> getAllMotifs() {
        return ResponseEntity.ok(motifService.getAllMotifs());
    }

    @Operation(summary = "Créer un motif", description = "Crée un nouveau motif de refus (RESPONSABLE uniquement)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Motif créé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @PostMapping
    public ResponseEntity<MotifResponse> createMotif(@Valid @RequestBody MotifRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(motifService.createMotif(request));
    }

    @Operation(summary = "Supprimer un motif", description = "Supprime un motif de refus (RESPONSABLE uniquement)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Motif supprimé"),
            @ApiResponse(responseCode = "404", description = "Motif non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMotif(
            @Parameter(description = "ID du motif") @PathVariable Integer id) {
        motifService.deleteMotif(id);
        return ResponseEntity.noContent().build();
    }
}
