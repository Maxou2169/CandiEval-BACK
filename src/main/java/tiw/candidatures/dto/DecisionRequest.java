package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requête de décision finale sur une candidature")
public class DecisionRequest {

    @NotBlank(message = "La décision est obligatoire")
    @Pattern(regexp = "ACCEPTE|REFUSE", message = "Décision invalide")
    @Schema(description = "Décision finale", example = "ACCEPTE", allowableValues = {"ACCEPTE", "REFUSE"})
    private String decision;

    @Schema(description = "Motif de la décision (optionnel)")
    private String motif;
}
