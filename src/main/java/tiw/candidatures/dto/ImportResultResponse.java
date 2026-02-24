package tiw.candidatures.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Réponse retournée après l'import d'un fichier ZIP contenant un Excel + des PDFs.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportResultResponse {

    /** Nombre total de lignes lues dans l'Excel */
    private int totalLignesExcel;

    /** Nombre de candidatures créées avec succès */
    private int candidaturesCrees;

    /** Nombre de candidatures dont le PDF a été trouvé et associé */
    private int pdfsAssocies;

    /** Nombre de candidatures sans PDF (bordereau manquant dans le ZIP) */
    private int pdfManquants;

    /** Nombre de doublons détectés (candidat déjà existant dans la session) */
    private int doublonsIgnores;

    /** Liste des identifiants EEF dont le PDF n'a pas été trouvé */
    @Builder.Default
    private List<String> identifiantsSansPdf = new ArrayList<>();

    /** Liste des identifiants EEF ignorés car déjà présents */
    @Builder.Default
    private List<String> identifiantsDoublons = new ArrayList<>();

    /** Messages d'avertissement éventuels */
    @Builder.Default
    private List<String> warnings = new ArrayList<>();
}
