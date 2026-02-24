package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tiw.candidatures.models.Motif;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Motif de refus d'une candidature")
public class MotifResponse {

    @Schema(description = "Identifiant du motif")
    private Integer id;

    @Schema(description = "Description du motif")
    private String description;

    public static MotifResponse from(Motif motif) {
        return MotifResponse.builder()
                .id(motif.getId())
                .description(motif.getDescription())
                .build();
    }
}
