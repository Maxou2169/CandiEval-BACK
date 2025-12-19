package tiw.candidatures.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "candidature_dernier_diplome")
@Getter
@Setter
public class CandidatureDernierDiplome {

    @Id
    private Integer candidatureId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "candidature")
    private Candidature candidature;

    @Column(name = "annee_obtention")
    private Integer anneeObtention;

    @Column(name = "ecole")
    private String ecole;

    @Column(name = "formation")
    private String formation;

    @Column(name = "niveau_etude")
    private String niveauEtude;

    @Column(name = "moyenne")
    private float moyenne;
}
