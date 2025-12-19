package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Réponse d'authentification contenant le token JWT")
public class AuthResponse {

    @Schema(description = "Token JWT", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "Type de token", example = "Bearer")
    private String type = "Bearer";

    @Schema(description = "ID de l'utilisateur", example = "1")
    private Integer userId;

    @Schema(description = "Email", example = "admin@lyon1.fr")
    private String email;

    @Schema(description = "Prénom", example = "Admin")
    private String prenom;

    @Schema(description = "Nom", example = "Système")
    private String nom;

    @Schema(description = "Rôles de l'utilisateur", example = "[\"ROLE_RESPONSABLE\", \"ROLE_EVALUATEUR\"]")
    private Set<String> roles;
}
