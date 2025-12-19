package tiw.candidatures.restapi;

import tiw.candidatures.dto.AuthResponse;
import tiw.candidatures.dto.LoginRequest;
import tiw.candidatures.dto.RegisterRequest;
import tiw.candidatures.dto.UserResponse;
import tiw.candidatures.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(
        name = "Authentification",
        description = "Endpoints pour l'authentification et la gestion des utilisateurs"
)
public class AuthApi {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(
            summary = "Connexion",
            description = """
            Authentifie un utilisateur et retourne un token JWT.
            
            **Utilisateurs de test (en dev):**
            - Admin : admin@lyon1.fr / admin123
            - Évaluateur : evaluateur@lyon1.fr / eval123
            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Connexion réussie",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(
                                    value = """
                    {
                        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                        "type": "Bearer",
                        "userId": 1,
                        "email": "admin@lyon1.fr",
                        "prenom": "Admin",
                        "nom": "Système",
                        "roles": ["ROLE_RESPONSABLE", "ROLE_EVALUATEUR"]
                    }
                    """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Identifiants invalides",
                    content = @Content(
                            examples = @ExampleObject(
                                    value = """
                    {
                        "message": "Bad credentials",
                        "status": 401
                    }
                    """
                            )
                    )
            )
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Identifiants de connexion",
            required = true,
            content = @Content(
                    examples = @ExampleObject(
                            name = "Admin",
                            value = """
                {
                    "email": "admin@lyon1.fr",
                    "password": "admin123"
                }
                """
                    )
            )
    )
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    @Operation(
            summary = "Inscription",
            description = """
            Crée un nouveau compte utilisateur.
            
            Le rôle ROLE_EVALUATEUR est attribué par défaut.
            Le responsable de formation peut ensuite attribuer d'autres rôles.
            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Inscription réussie",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Données invalides ou email déjà utilisé",
                    content = @Content(
                            examples = @ExampleObject(
                                    value = """
                    {
                        "message": "Email déjà utilisé",
                        "status": 400
                    }
                    """
                            )
                    )
            )
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Informations du nouvel utilisateur",
            required = true,
            content = @Content(
                    examples = @ExampleObject(
                            value = """
                {
                    "prenom": "Jean",
                    "nom": "Dupont",
                    "email": "jean.dupont@lyon1.fr",
                    "password": "motdepasse123"
                }
                """
                    )
            )
    )
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @Operation(
            summary = "Profil utilisateur",
            description = """
            Récupère les informations de l'utilisateur actuellement connecté.
            
            **Nécessite un token JWT valide.**
            """
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Profil récupéré avec succès",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class),
                            examples = @ExampleObject(
                                    value = """
                    {
                        "id": 1,
                        "prenom": "Admin",
                        "nom": "Système",
                        "email": "admin@lyon1.fr",
                        "roles": ["ROLE_RESPONSABLE", "ROLE_EVALUATEUR"]
                    }
                    """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Non authentifié - Token manquant ou invalide"
            )
    })
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponse response = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(response);
    }
}
