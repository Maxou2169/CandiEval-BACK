package tiw.candidatures.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Requête de connexion")
public class LoginRequest {

    @Schema(
            description = "Adresse email de l'utilisateur",
            example = "admin@lyon1.fr",
            required = true
    )
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format email invalide")
    private String email;

    @Schema(
            description = "Mot de passe",
            example = "admin123",
            required = true
    )
    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;
}
