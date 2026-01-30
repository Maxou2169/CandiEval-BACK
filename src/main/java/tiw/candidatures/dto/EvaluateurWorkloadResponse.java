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
@Schema(description = "Charge de travail d'un évaluateur")
public class EvaluateurWorkloadResponse {

    @Schema(description = "ID de l'évaluateur", example = "1")
    private Integer evaluateurId;

    @Schema(description = "Nom de l'évaluateur", example = "Dupont")
    private String nom;

    @Schema(description = "Prénom de l'évaluateur", example = "Jean")
    private String prenom;

    @Schema(description = "Nombre de candidatures assignées", example = "15")
    private Long assignedCount;

    @Schema(description = "Nombre de candidatures traitées", example = "10")
    private Long treatedCount;

    @Schema(description = "Pourcentage de progression", example = "66.67")
    private Double progressionPercentage;
}
