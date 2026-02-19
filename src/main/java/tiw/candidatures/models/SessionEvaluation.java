package tiw.candidatures.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "session_evaluation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SessionEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nom;

    @Column(name = "places_disponibles")
    private Integer placesDisponibles;

    @Column(name = "annee")
    private Integer annee;

    @Column(name = "statut")
    private String statut;

    @Column(name = "type")
    private String type;

    @Column(name = "date_limite")
    private LocalDate dateLimite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable")
    private Utilisateur responsable;

    @ManyToMany
    @JoinTable(
            name = "session_evaluateur",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<Utilisateur> evaluateurs;

    @ManyToMany
    @JoinTable(
            name = "session_motif",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "motif_id")
    )
    private Set<Motif> motifs = new HashSet<>();
}
