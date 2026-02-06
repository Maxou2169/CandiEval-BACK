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
@Schema(description = "Réponse paginée de candidatures")
public class CandidaturePageResponse {

    @Schema(description = "Liste des candidatures")
    private List<CandidatureListItemResponse> content;

    @Schema(description = "Numéro de la page courante", example = "0")
    private Integer pageNumber;

    @Schema(description = "Taille de la page", example = "10")
    private Integer pageSize;

    @Schema(description = "Nombre total d'éléments", example = "100")
    private Long totalElements;

    @Schema(description = "Nombre total de pages", example = "10")
    private Integer totalPages;

    @Schema(description = "Est-ce la première page", example = "true")
    private Boolean first;

    @Schema(description = "Est-ce la dernière page", example = "false")
    private Boolean last;
}
