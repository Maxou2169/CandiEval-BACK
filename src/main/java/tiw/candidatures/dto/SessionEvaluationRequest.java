package tiw.candidatures.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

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
    private List<Integer> motifIds;
}

