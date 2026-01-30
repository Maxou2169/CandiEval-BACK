package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Élément de liste de candidature")
public class CandidatureListItemResponse {

    @Schema(description = "ID de la candidature", example = "1")
    private Integer id;

    @Schema(description = "Référence de la candidature", example = "EEF00001")
    private String reference;

    @Schema(description = "ID du candidat", example = "1")
    private Integer candidatId;

    @Schema(description = "Nom du candidat", example = "Martin")
    private String candidatNom;

    @Schema(description = "Prénom du candidat", example = "Pierre")
    private String candidatPrenom;

    @Schema(description = "ID de l'évaluateur", example = "2")
    private Integer evaluateurId;

    @Schema(description = "Nom de l'évaluateur", example = "Dupont")
    private String evaluateurNom;

    @Schema(description = "Prénom de l'évaluateur", example = "Jean")
    private String evaluateurPrenom;

    @Schema(description = "État de la candidature", example = "EN_COURS")
    private String etat;

    @Schema(description = "Catégorie de la candidature", example = "OUI_PLUS_PLUS")
    private String categorie;

    @Schema(description = "Date de création")
    private LocalDateTime dateCreation;

    @Schema(description = "Date de mise à jour")
    private LocalDateTime dateMaj;
}
