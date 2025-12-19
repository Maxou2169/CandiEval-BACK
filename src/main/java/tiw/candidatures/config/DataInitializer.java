package tiw.candidatures.config;

import org.springframework.context.annotation.Profile;
import tiw.candidatures.models.Role;
import tiw.candidatures.models.RoleType;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.RoleRepository;
import tiw.candidatures.repositories.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initRoles();
        initDefaultUsers();
    }

    private void initRoles() {
        if (roleRepository.count() == 0) {
            Role roleResponsable = Role.builder()
                    .type(RoleType.ROLE_RESPONSABLE)
                    .description("Responsable de formation")
                    .build();

            Role roleEvaluateur = Role.builder()
                    .type(RoleType.ROLE_EVALUATEUR)
                    .description("Évaluateur de candidatures")
                    .build();

            roleRepository.save(roleResponsable);
            roleRepository.save(roleEvaluateur);

            log.info("Rôles initialisés avec succès");
        }
    }

    private void initDefaultUsers() {
        if (utilisateurRepository.count() == 0) {
            Role roleResponsable = roleRepository.findByType(RoleType.ROLE_RESPONSABLE)
                    .orElseThrow();
            Role roleEvaluateur = roleRepository.findByType(RoleType.ROLE_EVALUATEUR)
                    .orElseThrow();

            // Créer un responsable
            Utilisateur responsable = Utilisateur.builder()
                    .prenom("Admin")
                    .nom("Responsable")
                    .email("admin@lyon1.fr")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .roles(Set.of(roleResponsable, roleEvaluateur))
                    .build();

            // Créer un évaluateur
            Utilisateur evaluateur = Utilisateur.builder()
                    .prenom("Jean")
                    .nom("Évaluateur")
                    .email("evaluateur@lyon1.fr")
                    .passwordHash(passwordEncoder.encode("eval123"))
                    .roles(Set.of(roleEvaluateur))
                    .build();

            utilisateurRepository.save(responsable);
            utilisateurRepository.save(evaluateur);

            log.info("Utilisateurs par défaut créés : admin@lyon1.fr / admin123");
            log.info("                               evaluateur@lyon1.fr / eval123");
        }
    }
}
