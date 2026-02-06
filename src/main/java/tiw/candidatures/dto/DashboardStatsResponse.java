package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Statistiques du tableau de bord pour une session")
public class DashboardStatsResponse {

    @Schema(description = "ID de la session", example = "1")
    private Integer sessionId;

    @Schema(description = "Nom de la session", example = "Session 2024")
    private String sessionNom;

    @Schema(description = "Nombre total de candidatures", example = "100")
    private Long totalCandidatures;

    @Schema(description = "Nombre de candidatures évaluées", example = "50")
    private Long evaluatedCount;

    @Schema(description = "Pourcentage de candidatures évaluées", example = "50.0")
    private Double evaluatedPercentage;

    @Schema(description = "Nombre de candidatures catégorisées", example = "40")
    private Long categorizedCount;

    @Schema(description = "Pourcentage de candidatures catégorisées", example = "40.0")
    private Double categorizedPercentage;

    @Schema(description = "Nombre de candidatures en attente", example = "30")
    private Long pendingCount;

    @Schema(description = "Pourcentage de candidatures en attente", example = "30.0")
    private Double pendingPercentage;

    @Schema(description = "Charge de travail des évaluateurs")
    private List<EvaluateurWorkloadResponse> evaluateursWorkload;
}
