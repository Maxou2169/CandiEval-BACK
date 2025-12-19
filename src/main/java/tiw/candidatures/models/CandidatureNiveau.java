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
@Table(name = "candidature_niveau")
@Getter
@Setter
public class CandidatureNiveau {
    @Id
    private Integer candidatureId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "candidature")
    private Candidature candidature;

    @Column(name = "rang")
    private Integer rang;

    @Column(name = "moyenne")
    private Float moyenne;

    @Column(name = "niveau_data")
    private String niveauData;

    @Column(name = "niveau_dev")
    private String niveauDev;

    @Column(name = "nombre_absence_injustifiee")
    private Integer nombreAbsenceInjustifiee;

    @Column(name = "niveau_langue")
    private String niveauLangue;

    @Column(name = "score_global")
    private Float scoreGlobal;

}
