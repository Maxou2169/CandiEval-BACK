package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requête de transfert d'une candidature à un autre évaluateur")
public class TransferRequest {

    @NotNull(message = "L'ID de l'évaluateur cible est obligatoire")
    @Schema(description = "ID de l'évaluateur cible", example = "2")
    private Integer evaluateurId;
}
