package tiw.candidatures.dto;

import lombok.Data;
import tiw.candidatures.models.SessionEvaluation;

@Data
public class SessionEvaluationResponse {
    private Integer id;
    private Integer annee;
    private Integer idResponsable;
    private String nom;
    private Integer placesDisponibles;
    private String statut;
    private String type;

    public SessionEvaluationResponse() {
    }

    public SessionEvaluationResponse(SessionEvaluation session) {
        this.id = session.getId();
        this.annee = session.getAnnee();
        this.nom = session.getNom();
        this.placesDisponibles = session.getPlacesDisponibles();
        this.statut = session.getStatut();
        this.type = session.getType();

        if (session.getResponsable() != null) {
            this.idResponsable = session.getResponsable().getId();
        }
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public void setIdResponsable(Integer idResponsable) {
        this.idResponsable = idResponsable;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPlacesDisponibles(Integer placesDisponibles) {
        this.placesDisponibles = placesDisponibles;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public void setType(String type) {
        this.type = type;
    }
}

