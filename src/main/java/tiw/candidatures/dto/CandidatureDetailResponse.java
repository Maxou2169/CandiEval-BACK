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
@Schema(description = "Détails complets d'une candidature avec annotations")
public class CandidatureDetailResponse {

    @Schema(description = "ID de la candidature")
    private Integer id;

    @Schema(description = "Référence de la candidature", example = "EEF00001")
    private String reference;

    @Schema(description = "État de la candidature")
    private String etat;

    @Schema(description = "Catégorie de la candidature")
    private String categorie;

    @Schema(description = "Décision finale")
    private String decision;

    @Schema(description = "Date de création")
    private LocalDateTime dateCreation;

    @Schema(description = "Date de mise à jour")
    private LocalDateTime dateMaj;

    // Candidat info
    @Schema(description = "ID du candidat")
    private Integer candidatId;

    @Schema(description = "Nom du candidat")
    private String candidatNom;

    @Schema(description = "Prénom du candidat")
    private String candidatPrenom;

    @Schema(description = "Email du candidat")
    private String candidatEmail;

    // Evaluateur info
    @Schema(description = "ID de l'évaluateur")
    private Integer evaluateurId;

    @Schema(description = "Nom de l'évaluateur")
    private String evaluateurNom;

    @Schema(description = "Prénom de l'évaluateur")
    private String evaluateurPrenom;

    // Session info
    @Schema(description = "ID de la session")
    private Integer sessionId;

    @Schema(description = "Nom de la session")
    private String sessionNom;

    // Annotations
    @Schema(description = "Informations personnelles")
    private InfoPersoDto infoPerso;

    @Schema(description = "Dernier diplôme obtenu")
    private DernierDiplomeDto dernierDiplome;

    @Schema(description = "Année en cours")
    private AnneeEnCoursDto anneeEnCours;

    @Schema(description = "Recommandations")
    private RecommendationsDto recommendations;

    @Schema(description = "Évaluation du niveau")
    private NiveauDto niveau;

    // Navigation
    @Schema(description = "ID de la candidature précédente")
    private Integer previousId;

    @Schema(description = "ID de la candidature suivante")
    private Integer nextId;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InfoPersoDto {
        private Integer age;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DernierDiplomeDto {
        private Integer anneeObtention;
        private String ecole;
        private String formation;
        private String niveauEtude;
        private Float moyenne;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnneeEnCoursDto {
        private Boolean cesure;
        private String ecole;
        private String formation;
        private String niveauEtude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendationsDto {
        private String bilanLettres;
        private String labellisation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NiveauDto {
        private Integer rang;
        private Float moyenne;
        private String niveauData;
        private String niveauDev;
        private Integer nombreAbsenceInjustifiee;
        private String niveauLangue;
        private Float scoreGlobal;
    }
}
