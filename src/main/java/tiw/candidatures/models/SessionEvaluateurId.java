package tiw.candidatures.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionEvaluateurId implements Serializable {
    private Integer session_id;
    private Integer user_id;
}

