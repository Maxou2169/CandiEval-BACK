package tiw.candidatures.services;

import org.springframework.web.multipart.MultipartFile;
import tiw.candidatures.dto.ImportResultResponse;

/**
 * Service d'import des candidatures depuis un fichier ZIP.
 */
public interface ImportCandidatureService {

    /**
     * Importe les candidatures à partir d'un fichier ZIP contenant :
     * - Un fichier Excel (.xlsx) avec la liste des candidats
     * - Des fichiers PDF (bordereaux) nommés par identifiant EEF
     *
     * @param sessionId ID de la session d'évaluation
     * @param zipFile   le fichier ZIP uploadé
     * @return le résultat de l'import
     */
    ImportResultResponse importerZip(Integer sessionId, MultipartFile zipFile);
}
