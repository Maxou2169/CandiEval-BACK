package tiw.candidatures.dto;

import lombok.Data;
import tiw.candidatures.models.SessionEvaluation;

import java.time.LocalDate;

@Data
public class SessionEvaluationResponse {
    private Integer id;
    private Integer annee;
    private Integer idResponsable;
    private String nom;
    private Integer placesDisponibles;
    private String statut;
    private String type;
    private LocalDate dateLimite;

    public SessionEvaluationResponse() {
    }

    public SessionEvaluationResponse(SessionEvaluation session) {
        this.id = session.getId();
        this.annee = session.getAnnee();
        this.nom = session.getNom();
        this.placesDisponibles = session.getPlacesDisponibles();
        this.statut = session.getStatut();
        this.type = session.getType();
        this.dateLimite = session.getDateLimite();

        if (session.getResponsable() != null) {
            this.idResponsable = session.getResponsable().getId();
        }
    }
}
