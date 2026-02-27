package tiw.candidatures.config;

import org.springframework.context.annotation.Profile;
import tiw.candidatures.models.*;
import tiw.candidatures.repositories.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Component
@Profile({"dev", "test", "local", "h2"})
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionEvaluationRepository sessionEvaluationRepository;
    private final CandidatRepository candidatRepository;
    private final CandidatureRepository candidatureRepository;

    @Override
    public void run(String... args) {
        initRoles();
        initDefaultUsers();
        initTestData();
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

            // Créer des évaluateurs
            Utilisateur evaluateur1 = Utilisateur.builder()
                    .prenom("Jean")
                    .nom("Dupont")
                    .email("evaluateur@lyon1.fr")
                    .passwordHash(passwordEncoder.encode("eval123"))
                    .roles(Set.of(roleEvaluateur))
                    .build();

            Utilisateur evaluateur2 = Utilisateur.builder()
                    .prenom("Marie")
                    .nom("Martin")
                    .email("marie.martin@lyon1.fr")
                    .passwordHash(passwordEncoder.encode("eval123"))
                    .roles(Set.of(roleEvaluateur))
                    .build();

            utilisateurRepository.save(responsable);
            utilisateurRepository.save(evaluateur1);
            utilisateurRepository.save(evaluateur2);

            log.info("Utilisateurs par défaut créés : admin@lyon1.fr / admin123");
            log.info("                               evaluateur@lyon1.fr / eval123");
            log.info("                               marie.martin@lyon1.fr / eval123");
        }
    }

    private void initTestData() {
        if (sessionEvaluationRepository.count() == 0) {
            Utilisateur responsable = utilisateurRepository.findByEmail("admin@lyon1.fr").orElseThrow();
            Utilisateur evaluateur1 = utilisateurRepository.findByEmail("evaluateur@lyon1.fr").orElseThrow();
            Utilisateur evaluateur2 = utilisateurRepository.findByEmail("marie.martin@lyon1.fr").orElseThrow();

            // Créer une session
            SessionEvaluation session = new SessionEvaluation();
            session.setNom("Master TIW 2024");
            session.setPlacesDisponibles(30);
            session.setAnnee(2024);
            session.setStatut("OUVERTE");
            session.setType("MASTER");
            session.setDateLimite(LocalDate.of(2024, 12, 31));
            session.setResponsable(responsable);
            session.setEvaluateurs(Set.of(evaluateur1, evaluateur2));
            sessionEvaluationRepository.save(session);

            // Créer des candidats
            List<Candidat> candidats = createCandidats();

            // Créer des candidatures avec différents états
            createCandidatures(session, candidats, evaluateur1, evaluateur2);

            log.info("Données de test créées : 1 session, {} candidats, {} candidatures",
                    candidats.size(), candidatureRepository.count());
        }
    }

    private List<Candidat> createCandidats() {
        Candidat c1 = new Candidat();
        c1.setNom("Bernard");
        c1.setPrenom("Pierre");
        c1.setEmail("pierre.bernard@gmail.com");

        Candidat c2 = new Candidat();
        c2.setNom("Petit");
        c2.setPrenom("Sophie");
        c2.setEmail("sophie.petit@gmail.com");

        Candidat c3 = new Candidat();
        c3.setNom("Durand");
        c3.setPrenom("Lucas");
        c3.setEmail("lucas.durand@gmail.com");

        Candidat c4 = new Candidat();
        c4.setNom("Moreau");
        c4.setPrenom("Emma");
        c4.setEmail("emma.moreau@gmail.com");

        Candidat c5 = new Candidat();
        c5.setNom("Laurent");
        c5.setPrenom("Hugo");
        c5.setEmail("hugo.laurent@gmail.com");

        Candidat c6 = new Candidat();
        c6.setNom("Simon");
        c6.setPrenom("Lea");
        c6.setEmail("lea.simon@gmail.com");

        Candidat c7 = new Candidat();
        c7.setNom("Michel");
        c7.setPrenom("Thomas");
        c7.setEmail("thomas.michel@gmail.com");

        Candidat c8 = new Candidat();
        c8.setNom("Garcia");
        c8.setPrenom("Camille");
        c8.setEmail("camille.garcia@gmail.com");

        Candidat c9 = new Candidat();
        c9.setNom("David");
        c9.setPrenom("Nathan");
        c9.setEmail("nathan.david@gmail.com");

        Candidat c10 = new Candidat();
        c10.setNom("Bertrand");
        c10.setPrenom("Julie");
        c10.setEmail("julie.bertrand@gmail.com");

        return candidatRepository.saveAll(List.of(c1, c2, c3, c4, c5, c6, c7, c8, c9, c10));
    }

    private void createCandidatures(SessionEvaluation session, List<Candidat> candidats,
                                    Utilisateur eval1, Utilisateur eval2) {
        LocalDateTime now = LocalDateTime.now();
        Utilisateur responsable = session.getResponsable();

        // Candidatures EN_ATTENTE (assignées au responsable par défaut)
        Candidature cand1 = createCandidature(session, candidats.get(0), responsable, "EN_ATTENTE", null, now);
        Candidature cand2 = createCandidature(session, candidats.get(1), responsable, "EN_ATTENTE", null, now);

        // Candidatures EN_COURS (évaluateur assigné, en cours de traitement)
        Candidature cand3 = createCandidature(session, candidats.get(2), eval1, "EN_COURS", null, now.minusDays(2));
        Candidature cand4 = createCandidature(session, candidats.get(3), eval2, "EN_COURS", null, now.minusDays(1));

        // Candidatures CATEGORISEE (catégorie assignée)
        Candidature cand5 = createCandidature(session, candidats.get(4), eval1, "CATEGORISEE", "OUI_PLUS_PLUS", now.minusDays(5));
        Candidature cand6 = createCandidature(session, candidats.get(5), eval1, "CATEGORISEE", "OUI", now.minusDays(4));
        Candidature cand7 = createCandidature(session, candidats.get(6), eval2, "CATEGORISEE", "PEUT_ETRE", now.minusDays(3));

        // Candidatures EVALUEE (évaluation terminée)
        Candidature cand8 = createCandidature(session, candidats.get(7), eval1, "EVALUEE", "OUI_PLUS_PLUS", now.minusDays(10));
        Candidature cand9 = createCandidature(session, candidats.get(8), eval2, "EVALUEE", "OUI", now.minusDays(8));
        Candidature cand10 = createCandidature(session, candidats.get(9), eval2, "EVALUEE", "NON", now.minusDays(7));

        candidatureRepository.saveAll(List.of(cand1, cand2, cand3, cand4, cand5, cand6, cand7, cand8, cand9, cand10));
    }

    private Candidature createCandidature(SessionEvaluation session, Candidat candidat,
                                          Utilisateur evaluateur, String etat, String categorie,
                                          LocalDateTime dateCreation) {
        Candidature c = new Candidature();
        c.setSession(session);
        c.setCandidat(candidat);
        c.setEvaluateur(evaluateur);
        c.setEtat(etat);
        c.setCategorie(categorie);
        c.setDateCreation(dateCreation);
        c.setDateMaj(LocalDateTime.now());
        return c;
    }
}
