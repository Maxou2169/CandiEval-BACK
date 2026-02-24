package tiw.candidatures.restapi;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tiw.candidatures.dto.ImportResultResponse;
import tiw.candidatures.services.ImportCandidatureService;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
@Tag(name = "Import", description = "API d'import des candidatures via ZIP (Excel + PDFs)")
public class ImportApi {

    private final ImportCandidatureService importCandidatureService;

    @Operation(
            summary = "Importer des candidatures depuis un ZIP",
            description = """
                    Upload un fichier ZIP contenant :
                    - **Un fichier Excel (.xlsx)** avec les colonnes : Identifiant EEF, NOM, Prénoms, Adresse courriel
                    - **Des fichiers PDF** nommés par identifiant EEF (ex: XY12-34567-C89-001.pdf)
                    
                    Le système va :
                    1. Extraire le ZIP
                    2. Lire l'Excel pour créer les candidats et candidatures
                    3. Associer chaque PDF au candidat correspondant via l'identifiant EEF
                    4. Les candidatures sans PDF sont quand même créées (signalées dans la réponse)
                    5. Les doublons (même identifiant EEF dans la même session) sont ignorés
                    
                    Toutes les candidatures sont assignées par défaut au responsable de la session.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Import effectué avec succès",
                    content = @Content(schema = @Schema(implementation = ImportResultResponse.class))),
            @ApiResponse(responseCode = "400", description = "Fichier ZIP invalide ou Excel mal formaté"),
            @ApiResponse(responseCode = "404", description = "Session non trouvée"),
            @ApiResponse(responseCode = "403", description = "Accès réservé au responsable")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    @PostMapping(value = "/{sessionId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResultResponse> importerCandidatures(
            @Parameter(description = "ID de la session d'évaluation") @PathVariable Integer sessionId,
            @Parameter(description = "Fichier ZIP contenant l'Excel et les PDFs") @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        ImportResultResponse result = importCandidatureService.importerZip(sessionId, file);
        return ResponseEntity.ok(result);
    }
}
