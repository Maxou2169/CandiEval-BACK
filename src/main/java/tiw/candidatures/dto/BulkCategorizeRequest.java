package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requête de catégorisation en masse de candidatures")
public class BulkCategorizeRequest {

    @NotEmpty(message = "La liste des candidatures est obligatoire")
    @Schema(description = "Liste des identifiants de candidatures à catégoriser")
    private List<Integer> candidatureIds;

    @NotBlank(message = "La catégorie est obligatoire")
    @Pattern(regexp = "OUI_PLUS_PLUS|OUI|PEUT_ETRE|NON", message = "Catégorie invalide")
    @Schema(description = "Catégorie à appliquer", example = "OUI", allowableValues = {"OUI_PLUS_PLUS", "OUI", "PEUT_ETRE", "NON"})
    private String categorie;
}
