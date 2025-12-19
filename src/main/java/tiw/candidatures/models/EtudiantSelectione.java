package tiw.candidatures.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "etudiant_selectionne")
@Getter
@Setter
public class EtudiantSelectione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "candidature")
    private Candidature candidature;

    @Column(name = "ecole")
    private String ecole;

    @Column(name = "annee")
    private Integer annee;

}
