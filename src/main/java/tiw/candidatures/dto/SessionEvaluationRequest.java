package tiw.candidatures.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SessionEvaluationRequest {
    private String nom;
    private Integer placesDisponibles;
    private Integer annee;
    private String statut;
    private String type;
    private LocalDate dateLimite;
}

