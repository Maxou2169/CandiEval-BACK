package tiw.candidatures.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateRoleRequest {

    @NotBlank(message = "Le rôle est obligatoire")
    private String role; // "ROLE_RESPONSABLE" ou "ROLE_EVALUATEUR"
}