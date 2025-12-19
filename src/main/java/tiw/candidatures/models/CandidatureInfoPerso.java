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
@Table(name = "candidature_info_perso")
@Getter
@Setter
public class CandidatureInfoPerso {

    @Id
    private Integer candidatureId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "candidature")
    private Candidature candidature;

    @Column(name = "age")
    private Integer age;
}
