package tiw.candidatures.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.dto.ImportResultResponse;
import tiw.candidatures.models.Candidat;
import tiw.candidatures.models.Candidature;
import tiw.candidatures.models.Document;
import tiw.candidatures.models.SessionEvaluation;
import tiw.candidatures.repositories.*;
import tiw.candidatures.services.ImportCandidatureService;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImportCandidatureServiceImpl implements ImportCandidatureService {

    private final SessionEvaluationRepository sessionEvaluationRepository;
    private final CandidatRepository candidatRepository;
    private final CandidatureRepository candidatureRepository;
    private final DocumentRepository documentRepository;

    @Value("${app.storage.base-path:./data/uploads}")
    private String storagePath;

    @Override
    @Transactional
    public ImportResultResponse importerZip(Integer sessionId, MultipartFile zipFile) {
        // 1. Vérifier la session
        SessionEvaluation session = sessionEvaluationRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Session non trouvée: " + sessionId));

        // 2. Extraire le ZIP en mémoire
        Map<String, byte[]> fichiers = extraireZip(zipFile);

        // 3. Trouver le fichier Excel
        String excelKey = fichiers.keySet().stream()
                .filter(name -> name.toLowerCase().endsWith(".xlsx") || name.toLowerCase().endsWith(".xls"))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Aucun fichier Excel (.xlsx/.xls) trouvé dans le ZIP"));

        byte[] excelBytes = fichiers.get(excelKey);

        // 4. Collecter les PDFs disponibles (clé = nom du fichier sans extension, en minuscules)
        Map<String, byte[]> pdfsParIdentifiant = new HashMap<>();
        for (Map.Entry<String, byte[]> entry : fichiers.entrySet()) {
            String nomFichier = entry.getKey();
            if (nomFichier.toLowerCase().endsWith(".pdf")) {
                // Extraire le nom sans chemin ni extension
                String nomSansExt = extraireNomFichierSansExtension(nomFichier);
                pdfsParIdentifiant.put(nomSansExt.toLowerCase(), entry.getValue());
            }
        }

        // 5. Parser l'Excel et créer les candidatures
        return traiterExcelEtCreerCandidatures(session, excelBytes, pdfsParIdentifiant);
    }

    /**
     * Extrait tous les fichiers du ZIP en mémoire.
     */
    private Map<String, byte[]> extraireZip(MultipartFile zipFile) {
        Map<String, byte[]> fichiers = new HashMap<>();
        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String nomFichier = entry.getName();
                // Ignorer les fichiers cachés/système Mac
                if (nomFichier.startsWith("__MACOSX") || nomFichier.startsWith(".")) continue;

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int len;
                while ((len = zis.read(buffer)) > 0) {
                    baos.write(buffer, 0, len);
                }
                fichiers.put(nomFichier, baos.toByteArray());
                zis.closeEntry();
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Erreur lors de l'extraction du ZIP: " + e.getMessage());
        }
        return fichiers;
    }

    /**
     * Lit le fichier Excel, crée les candidats et candidatures, associe les PDFs.
     */
    private ImportResultResponse traiterExcelEtCreerCandidatures(
            SessionEvaluation session,
            byte[] excelBytes,
            Map<String, byte[]> pdfsParIdentifiant) {

        ImportResultResponse.ImportResultResponseBuilder result = ImportResultResponse.builder();
        List<String> sansPdf = new ArrayList<>();
        List<String> doublons = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        int candidaturesCrees = 0;
        int pdfsAssocies = 0;
        int totalLignes = 0;

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            Sheet sheet = workbook.getSheetAt(0);

            // Trouver la ligne d'en-tête avec les colonnes attendues
            int headerRowIndex = trouverLigneEntete(sheet);
            if (headerRowIndex < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Impossible de trouver la ligne d'en-tête dans l'Excel. " +
                        "Colonnes attendues: Identifiant EEF, NOM, Prénoms, Adresse courriel");
            }

            Row headerRow = sheet.getRow(headerRowIndex);
            Map<String, Integer> colonneIndex = mapperColonnes(headerRow);

            // Vérifier colonnes obligatoires
            if (!colonneIndex.containsKey("identifiant") || !colonneIndex.containsKey("nom")
                    || !colonneIndex.containsKey("prenom") || !colonneIndex.containsKey("email")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Colonnes obligatoires manquantes dans l'Excel. " +
                        "Colonnes trouvées: " + colonneIndex.keySet());
            }

            // Parcourir les lignes de données
            for (int i = headerRowIndex + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String identifiant = getCellStringValue(row, colonneIndex.get("identifiant"));
                String nom = getCellStringValue(row, colonneIndex.get("nom"));
                String prenom = getCellStringValue(row, colonneIndex.get("prenom"));
                String email = getCellStringValue(row, colonneIndex.get("email"));

                // Ignorer les lignes vides
                if (identifiant == null || identifiant.isBlank()) continue;
                if (nom == null || nom.isBlank()) continue;

                // Ignorer les lignes qui ne sont pas des données candidat
                // (ex: "NOMBRE TOTAL DE DOSSIERS...", textes d'instructions)
                // Un identifiant EEF valide contient au moins un tiret et fait moins de 30 chars
                if (!identifiant.contains("-") || identifiant.length() > 30) {
                    warnings.add("Ligne " + (i + 1) + " ignorée (identifiant invalide) : " + identifiant.substring(0, Math.min(identifiant.length(), 40)));
                    continue;
                }

                totalLignes++;

                // Vérifier doublon : même identifiant EEF dans la même session
                Optional<Candidat> candidatExistant = candidatRepository.findByIdentifiantEef(identifiant);
                if (candidatExistant.isPresent()) {
                    // Vérifier s'il a déjà une candidature dans cette session
                    boolean dejaDansSession = candidatureRepository
                            .findAll().stream()
                            .anyMatch(c -> c.getCandidat().getId().equals(candidatExistant.get().getId())
                                    && c.getSession().getId().equals(session.getId()));
                    if (dejaDansSession) {
                        doublons.add(identifiant);
                        continue;
                    }
                }

                // Créer ou récupérer le candidat
                Candidat candidat = candidatExistant.orElseGet(() -> {
                    Candidat nouveau = new Candidat();
                    nouveau.setIdentifiantEef(identifiant);
                    nouveau.setNom(nom);
                    nouveau.setPrenom(prenom != null ? prenom : "");
                    nouveau.setEmail(email != null ? email : "");
                    return candidatRepository.save(nouveau);
                });

                // Créer la candidature
                Candidature candidature = new Candidature();
                candidature.setCandidat(candidat);
                candidature.setSession(session);
                candidature.setEvaluateur(session.getResponsable()); // Par défaut: le responsable
                candidature.setEtat("EN_ATTENTE");
                candidature.setDateCreation(LocalDateTime.now());
                candidature.setDateMaj(LocalDateTime.now());
                candidature = candidatureRepository.save(candidature);
                candidaturesCrees++;

                // Chercher le PDF correspondant
                byte[] pdfBytes = pdfsParIdentifiant.get(identifiant.toLowerCase());
                if (pdfBytes != null) {
                    String cheminPdf = sauvegarderPdf(session.getId(), identifiant, pdfBytes);
                    Document doc = new Document();
                    doc.setCandidature(candidature);
                    doc.setCheminFichier(cheminPdf);
                    documentRepository.save(doc);
                    pdfsAssocies++;
                } else {
                    sansPdf.add(identifiant);
                }
            }

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erreur lors du parsing Excel", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Erreur lors de la lecture du fichier Excel: " + e.getMessage());
        }

        return result
                .totalLignesExcel(totalLignes)
                .candidaturesCrees(candidaturesCrees)
                .pdfsAssocies(pdfsAssocies)
                .pdfManquants(sansPdf.size())
                .doublonsIgnores(doublons.size())
                .identifiantsSansPdf(sansPdf)
                .identifiantsDoublons(doublons)
                .warnings(warnings)
                .build();
    }

    /**
     * Cherche la ligne d'en-tête dans le fichier Excel.
     * L'en-tête est identifiée quand on trouve au moins 3 colonnes attendues
     * (identifiant, nom, prenom/email) dans des cellules SÉPARÉES de la même ligne.
     * Cela évite les faux positifs avec les lignes d'instructions qui contiennent
     * ces mots dans de longs blocs de texte.
     */
    private int trouverLigneEntete(Sheet sheet) {
        for (int i = 0; i <= Math.min(sheet.getLastRowNum(), 50); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            boolean hasIdentifiant = false;
            boolean hasNom = false;
            boolean hasPrenomOrEmail = false;

            for (int j = 0; j < row.getLastCellNum(); j++) {
                Cell cell = row.getCell(j);
                if (cell == null) continue;
                String val = getCellAsString(cell).toLowerCase().trim();
                // On vérifie que la cellule commence par ou est principalement le mot-clé,
                // pas juste un long paragraphe qui le contient par hasard.
                // Tolérance : les en-têtes EEF ont du texte additionnel après le titre
                String premiereLigne = val.split("\\n")[0].trim();

                if (premiereLigne.contains("identifiant")) {
                    hasIdentifiant = true;
                } else if (premiereLigne.equals("nom") || premiereLigne.equals("noms")) {
                    hasNom = true;
                } else if (premiereLigne.contains("prénom") || premiereLigne.contains("prenom")
                        || premiereLigne.equals("prénoms")) {
                    hasPrenomOrEmail = true;
                } else if (premiereLigne.contains("courriel") || premiereLigne.contains("email")
                        || premiereLigne.contains("mail")) {
                    hasPrenomOrEmail = true;
                }
            }

            // L'en-tête doit contenir au minimum identifiant + nom + (prenom ou email)
            if (hasIdentifiant && hasNom && hasPrenomOrEmail) {
                log.info("En-tête Excel trouvée à la ligne {}", i);
                return i;
            }
        }
        return -1;
    }

    /**
     * Mappe les colonnes de l'en-tête vers des clés normalisées.
     * On utilise uniquement la première ligne de chaque cellule pour éviter
     * les faux positifs avec les longs blocs de texte des fichiers EEF.
     */
    private Map<String, Integer> mapperColonnes(Row headerRow) {
        Map<String, Integer> colonnes = new HashMap<>();
        for (int j = 0; j < headerRow.getLastCellNum(); j++) {
            Cell cell = headerRow.getCell(j);
            if (cell == null) continue;
            String valComplete = getCellAsString(cell).toLowerCase().trim();
            // Prendre seulement la première ligne pour le mapping
            String val = valComplete.split("\\n")[0].trim();

            if (val.contains("identifiant")) {
                colonnes.put("identifiant", j);
            } else if (val.equals("nom") || val.equals("noms")) {
                colonnes.put("nom", j);
            } else if (val.contains("prénom") || val.contains("prenom") || val.contains("prénoms")) {
                colonnes.put("prenom", j);
            } else if (val.contains("courriel") || val.contains("email") || val.contains("mail") || val.contains("adresse courriel")) {
                colonnes.put("email", j);
            } else if (val.contains("decision") || val.contains("décision")) {
                colonnes.put("decision", j);
            } else if (val.contains("observation")) {
                colonnes.put("observation", j);
            }
        }
        log.info("Colonnes mappées : {}", colonnes);
        return colonnes;
    }

    /**
     * Récupère la valeur textuelle d'une cellule.
     */
    private String getCellStringValue(Row row, Integer colIndex) {
        if (colIndex == null) return null;
        Cell cell = row.getCell(colIndex);
        if (cell == null) return null;
        return getCellAsString(cell).trim();
    }

    private String getCellAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue();
                } catch (Exception e) {
                    yield String.valueOf(cell.getNumericCellValue());
                }
            }
            default -> "";
        };
    }

    /**
     * Sauvegarde un PDF sur le disque et retourne le chemin relatif.
     */
    private String sauvegarderPdf(Integer sessionId, String identifiant, byte[] pdfBytes) {
        try {
            Path dossierSession = Paths.get(storagePath, "sessions", String.valueOf(sessionId), "pdfs");
            Files.createDirectories(dossierSession);
            String nomFichier = identifiant + ".pdf";
            Path cheminFichier = dossierSession.resolve(nomFichier);
            Files.write(cheminFichier, pdfBytes);
            // Retourner le chemin relatif
            return Paths.get("sessions", String.valueOf(sessionId), "pdfs", nomFichier).toString();
        } catch (IOException e) {
            log.error("Erreur sauvegarde PDF pour {}: {}", identifiant, e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erreur lors de la sauvegarde du PDF: " + e.getMessage());
        }
    }

    /**
     * Extrait le nom de fichier sans son chemin ni son extension.
     * Ex: "bordereaux/XY12-34567-C89-001.pdf" -> "XY12-34567-C89-001"
     */
    private String extraireNomFichierSansExtension(String cheminComplet) {
        String nomFichier = cheminComplet;
        // Retirer le chemin
        int lastSlash = Math.max(nomFichier.lastIndexOf('/'), nomFichier.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            nomFichier = nomFichier.substring(lastSlash + 1);
        }
        // Retirer l'extension
        int lastDot = nomFichier.lastIndexOf('.');
        if (lastDot >= 0) {
            nomFichier = nomFichier.substring(0, lastDot);
        }
        return nomFichier;
    }
}
