package tiw.candidatures.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "candidature")
@Getter
@Setter
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "candidat")
    private Candidat candidat;

    @ManyToOne
    @JoinColumn(name = "session")
    private SessionEvaluation session;

    @ManyToOne
    @JoinColumn(name = "evaluateur")
    private Utilisateur evaluateur;

    @Column(name = "etat")
    private String etat;

    @Column(name = "categorie")
    private String categorie;

    @Column(name = "decision")
    private String decision;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @Column(name = "date_maj")
    private LocalDateTime dateMaj;

    @OneToOne(mappedBy = "candidature", cascade = CascadeType.ALL)
    private CandidatureRecommendations recommendations;

    @OneToOne(mappedBy = "candidature", cascade = CascadeType.ALL)
    private CandidatureAnneeEnCours anneeEnCours;

    @OneToOne(mappedBy = "candidature", cascade = CascadeType.ALL)
    private CandidatureDernierDiplome dernierDiplome;

    @OneToOne(mappedBy = "candidature", cascade = CascadeType.ALL)
    private CandidatureInfoPerso infoPerso;

    @OneToOne(mappedBy = "candidature", cascade = CascadeType.ALL)
    private CandidatureNiveau niveau;

    @OneToMany(mappedBy = "candidature")
    private List<Document> documents;
}
