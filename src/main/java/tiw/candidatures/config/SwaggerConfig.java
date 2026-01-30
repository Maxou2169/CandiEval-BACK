package tiw.candidatures.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("candidatures-api")
                .pathsToMatch("/api/**")
                .packagesToScan("tiw.candidatures")
                .build();
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gestion des Candidatures")
                        .version("1.0.0")
                        .description("""
                            API REST pour la gestion des candidatures hors Lyon1.
                            
                            ## Authentification
                            L'API utilise JWT (JSON Web Tokens) pour l'authentification.
                            
                            ### Pour utiliser l'API :
                            1. Appelez `/api/auth/login` avec vos identifiants
                            2. Récupérez le token dans la réponse
                            3. Cliquez sur le bouton "Authorize" 🔓 en haut à droite
                            4. Entrez : `Bearer {votre_token}`
                            5. Vous pouvez maintenant tester tous les endpoints protégés
                            
                            ## Rôles
                            - **ROLE_RESPONSABLE** : Accès complet (gestion sessions, décisions finales)
                            - **ROLE_EVALUATEUR** : Évaluation des candidatures assignées
                            """)
                        .contact(new Contact()
                                .name("Équipe TIW M2")
                                .email("contact@lyon1.fr")
                                .url("https://lyon1.fr"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Serveur local"),
                        new Server()
                                .url("http://192.168.74.154:8080")
                                .description("Serveur de test")
                ))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Entrez le token JWT. Format: Bearer {token}")));
    }
}
