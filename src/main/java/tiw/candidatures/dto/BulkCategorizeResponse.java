package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Résultat de la catégorisation en masse")
public class BulkCategorizeResponse {

    @Schema(description = "Nombre de candidatures mises à jour avec succès")
    private int updated;

    @Schema(description = "Nombre de candidatures ignorées (introuvables ou déjà évaluées)")
    private int skipped;

    @Schema(description = "Catégorie appliquée")
    private String categorie;
}
