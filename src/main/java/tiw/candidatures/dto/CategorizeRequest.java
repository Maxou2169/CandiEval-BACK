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
@Schema(description = "Requête de catégorisation d'une candidature")
public class CategorizeRequest {

    @NotBlank(message = "La catégorie est obligatoire")
    @Pattern(regexp = "OUI_PLUS_PLUS|OUI|PEUT_ETRE|NON", message = "Catégorie invalide")
    @Schema(description = "Catégorie", example = "OUI_PLUS_PLUS", allowableValues = {"OUI_PLUS_PLUS", "OUI", "PEUT_ETRE", "NON"})
    private String categorie;
}
