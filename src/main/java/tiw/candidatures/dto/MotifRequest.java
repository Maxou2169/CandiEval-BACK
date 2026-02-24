package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requête de création d'un motif de refus")
public class MotifRequest {

    @NotBlank(message = "La description est obligatoire")
    @Schema(description = "Description du motif de refus", example = "Profil insuffisant")
    private String description;
}
