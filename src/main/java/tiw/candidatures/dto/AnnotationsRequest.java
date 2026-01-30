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
@Schema(description = "Requête de mise à jour des annotations d'une candidature")
public class AnnotationsRequest {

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
