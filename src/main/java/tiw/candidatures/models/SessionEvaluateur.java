package tiw.candidatures.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "session_evaluateur")
@IdClass(SessionEvaluateurId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionEvaluateur {

    @Id
    @Column(name = "session_id")
    private Integer session_id;

    @Id
    @Column(name = "user_id")
    private Integer user_id;
}

