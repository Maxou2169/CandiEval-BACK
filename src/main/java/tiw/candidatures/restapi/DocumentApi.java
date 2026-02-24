package tiw.candidatures.restapi;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.models.Document;
import tiw.candidatures.repositories.DocumentRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Tag(name = "Documents", description = "API de téléchargement des PDFs des candidatures")
public class DocumentApi {

    private final DocumentRepository documentRepository;

    @Value("${app.storage.base-path:./data/uploads}")
    private String storagePath;

    @Operation(summary = "Télécharger le PDF d'un document",
            description = "Retourne le fichier PDF associé à un document par son ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF retourné avec succès"),
            @ApiResponse(responseCode = "404", description = "Document non trouvé ou fichier absent du disque")
    })
    @PreAuthorize("hasRole('ROLE_RESPONSABLE') or hasRole('ROLE_EVALUATEUR')")
    @GetMapping("/{documentId}/pdf")
    public ResponseEntity<Resource> telechargerPdf(
            @Parameter(description = "ID du document") @PathVariable Integer documentId) {

        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Document non trouvé: " + documentId));

        Path cheminFichier = Paths.get(storagePath, doc.getCheminFichier());
        if (!Files.exists(cheminFichier)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Fichier PDF introuvable sur le disque: " + doc.getCheminFichier());
        }

        Resource resource = new FileSystemResource(cheminFichier);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + cheminFichier.getFileName() + "\"")
                .body(resource);
    }
}
