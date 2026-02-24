package tiw.candidatures.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tiw.candidatures.dto.*;
import tiw.candidatures.models.*;
import tiw.candidatures.repositories.CandidatureRepository;
import tiw.candidatures.repositories.CandidatureSpecification;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.CandidatureService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CandidatureServiceImpl implements CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Override
    public CandidaturePageResponse getCandidatures(
            Integer sessionId,
            Integer evaluateurId,
            String etat,
            String categorie,
            String search,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreation"));

        Page<Candidature> candidaturePage = candidatureRepository.findAll(
                CandidatureSpecification.withFilters(sessionId, evaluateurId, etat, categorie, search),
                pageable);

        return mapToPageResponse(candidaturePage);
    }

    @Override
    public CandidaturePageResponse getMyCandidatures(
            Integer sessionId,
            Integer currentUserId,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreation"));

        Page<Candidature> candidaturePage = candidatureRepository.findBySessionIdAndEvaluateurId(
                sessionId, currentUserId, pageable);

        return mapToPageResponse(candidaturePage);
    }

    @Override
    public CandidatureDetailResponse getCandidatureDetail(Integer candidatureId, Integer sessionId) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("Candidature non trouvée: " + candidatureId));

        Integer effectiveSessionId = sessionId != null ? sessionId : candidature.getSession().getId();

        Integer previousId = candidatureRepository.findPreviousId(effectiveSessionId, candidatureId);
        Integer nextId = candidatureRepository.findNextId(effectiveSessionId, candidatureId);

        return mapToDetailResponse(candidature, previousId, nextId);
    }

    @Override
    @Transactional
    public CandidatureDetailResponse saveAnnotations(Integer candidatureId, AnnotationsRequest request) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("Candidature non trouvée: " + candidatureId));

        // Update InfoPerso
        if (request.getInfoPerso() != null) {
            CandidatureInfoPerso infoPerso = candidature.getInfoPerso();
            if (infoPerso == null) {
                infoPerso = new CandidatureInfoPerso();
                infoPerso.setCandidature(candidature);
                candidature.setInfoPerso(infoPerso);
            }
            infoPerso.setAge(request.getInfoPerso().getAge());
        }

        // Update DernierDiplome
        if (request.getDernierDiplome() != null) {
            CandidatureDernierDiplome dernierDiplome = candidature.getDernierDiplome();
            if (dernierDiplome == null) {
                dernierDiplome = new CandidatureDernierDiplome();
                dernierDiplome.setCandidature(candidature);
                candidature.setDernierDiplome(dernierDiplome);
            }
            dernierDiplome.setAnneeObtention(request.getDernierDiplome().getAnneeObtention());
            dernierDiplome.setEcole(request.getDernierDiplome().getEcole());
            dernierDiplome.setFormation(request.getDernierDiplome().getFormation());
            dernierDiplome.setNiveauEtude(request.getDernierDiplome().getNiveauEtude());
            if (request.getDernierDiplome().getMoyenne() != null) {
                dernierDiplome.setMoyenne(request.getDernierDiplome().getMoyenne());
            }
        }

        // Update AnneeEnCours
        if (request.getAnneeEnCours() != null) {
            CandidatureAnneeEnCours anneeEnCours = candidature.getAnneeEnCours();
            if (anneeEnCours == null) {
                anneeEnCours = new CandidatureAnneeEnCours();
                anneeEnCours.setCandidature(candidature);
                candidature.setAnneeEnCours(anneeEnCours);
            }
            anneeEnCours.setCesure(request.getAnneeEnCours().getCesure());
            anneeEnCours.setEcole(request.getAnneeEnCours().getEcole());
            anneeEnCours.setFormation(request.getAnneeEnCours().getFormation());
            anneeEnCours.setNiveauEtude(request.getAnneeEnCours().getNiveauEtude());
        }

        // Update Recommendations
        if (request.getRecommendations() != null) {
            CandidatureRecommendations recommendations = candidature.getRecommendations();
            if (recommendations == null) {
                recommendations = new CandidatureRecommendations();
                recommendations.setCandidature(candidature);
                candidature.setRecommendations(recommendations);
            }
            recommendations.setBilanLettres(request.getRecommendations().getBilanLettres());
            recommendations.setLabellisation(request.getRecommendations().getLabellisation());
        }

        // Update Niveau
        if (request.getNiveau() != null) {
            CandidatureNiveau niveau = candidature.getNiveau();
            if (niveau == null) {
                niveau = new CandidatureNiveau();
                niveau.setCandidature(candidature);
                candidature.setNiveau(niveau);
            }
            niveau.setRang(request.getNiveau().getRang());
            niveau.setMoyenne(request.getNiveau().getMoyenne());
            niveau.setNiveauData(request.getNiveau().getNiveauData());
            niveau.setNiveauDev(request.getNiveau().getNiveauDev());
            niveau.setNombreAbsenceInjustifiee(request.getNiveau().getNombreAbsenceInjustifiee());
            niveau.setNiveauLangue(request.getNiveau().getNiveauLangue());
            niveau.setScoreGlobal(request.getNiveau().getScoreGlobal());
        }

        // Update etat if still EN_ATTENTE
        if ("EN_ATTENTE".equals(candidature.getEtat())) {
            candidature.setEtat("EN_COURS");
        }

        candidature.setDateMaj(LocalDateTime.now());
        candidatureRepository.save(candidature);

        return getCandidatureDetail(candidatureId, null);
    }

    @Override
    @Transactional
    public CandidatureDetailResponse categorize(Integer candidatureId, CategorizeRequest request) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("Candidature non trouvée: " + candidatureId));

        candidature.setCategorie(request.getCategorie());
        candidature.setEtat("CATEGORISEE");
        candidature.setDateMaj(LocalDateTime.now());
        candidatureRepository.save(candidature);

        return getCandidatureDetail(candidatureId, null);
    }

    @Override
    @Transactional
    public CandidatureDetailResponse transfer(Integer candidatureId, TransferRequest request) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("Candidature non trouvée: " + candidatureId));

        Utilisateur newEvaluateur = utilisateurRepository.findById(request.getEvaluateurId())
                .orElseThrow(() -> new IllegalArgumentException("Évaluateur non trouvé: " + request.getEvaluateurId()));

        candidature.setEvaluateur(newEvaluateur);
        candidature.setDateMaj(LocalDateTime.now());
        candidatureRepository.save(candidature);

        return getCandidatureDetail(candidatureId, null);
    }

    @Override
    @Transactional
    public CandidatureDetailResponse decide(Integer candidatureId, DecisionRequest request) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("Candidature non trouvée: " + candidatureId));

        candidature.setDecision(request.getDecision());
        candidature.setEtat("EVALUEE");
        candidature.setDateMaj(LocalDateTime.now());
        candidatureRepository.save(candidature);

        return getCandidatureDetail(candidatureId, null);
    }

    @Override
    @Transactional
    public BulkCategorizeResponse bulkCategorize(BulkCategorizeRequest request) {
        int updated = 0;
        int skipped = 0;

        for (Integer id : request.getCandidatureIds()) {
            var optCandidature = candidatureRepository.findById(id);
            if (optCandidature.isEmpty()) {
                skipped++;
                continue;
            }
            Candidature candidature = optCandidature.get();
            // On ne recatégorise pas les candidatures déjà évaluées définitivement
            if ("EVALUEE".equals(candidature.getEtat())) {
                skipped++;
                continue;
            }
            candidature.setCategorie(request.getCategorie());
            candidature.setEtat("CATEGORISEE");
            candidature.setDateMaj(LocalDateTime.now());
            candidatureRepository.save(candidature);
            updated++;
        }

        return BulkCategorizeResponse.builder()
                .updated(updated)
                .skipped(skipped)
                .categorie(request.getCategorie())
                .build();
    }

    private CandidaturePageResponse mapToPageResponse(Page<Candidature> candidaturePage) {
        List<CandidatureListItemResponse> content = candidaturePage.getContent().stream()
                .map(this::mapToListItem)
                .toList();

        return CandidaturePageResponse.builder()
                .content(content)
                .pageNumber(candidaturePage.getNumber())
                .pageSize(candidaturePage.getSize())
                .totalElements(candidaturePage.getTotalElements())
                .totalPages(candidaturePage.getTotalPages())
                .first(candidaturePage.isFirst())
                .last(candidaturePage.isLast())
                .build();
    }

    private CandidatureListItemResponse mapToListItem(Candidature candidature) {
        String reference = String.format("EEF%05d", candidature.getId());

        CandidatureListItemResponse.CandidatureListItemResponseBuilder builder = CandidatureListItemResponse.builder()
                .id(candidature.getId())
                .reference(reference)
                .etat(candidature.getEtat())
                .categorie(candidature.getCategorie())
                .dateCreation(candidature.getDateCreation())
                .dateMaj(candidature.getDateMaj());

        if (candidature.getCandidat() != null) {
            builder.candidatId(candidature.getCandidat().getId())
                    .candidatNom(candidature.getCandidat().getNom())
                    .candidatPrenom(candidature.getCandidat().getPrenom());
        }

        if (candidature.getEvaluateur() != null) {
            builder.evaluateurId(candidature.getEvaluateur().getId())
                    .evaluateurNom(candidature.getEvaluateur().getNom())
                    .evaluateurPrenom(candidature.getEvaluateur().getPrenom());
        }

        return builder.build();
    }

    private CandidatureDetailResponse mapToDetailResponse(Candidature candidature, Integer previousId, Integer nextId) {
        String reference = String.format("EEF%05d", candidature.getId());

        CandidatureDetailResponse.CandidatureDetailResponseBuilder builder = CandidatureDetailResponse.builder()
                .id(candidature.getId())
                .reference(reference)
                .etat(candidature.getEtat())
                .categorie(candidature.getCategorie())
                .decision(candidature.getDecision())
                .dateCreation(candidature.getDateCreation())
                .dateMaj(candidature.getDateMaj())
                .previousId(previousId)
                .nextId(nextId);

        // Candidat
        if (candidature.getCandidat() != null) {
            builder.candidatId(candidature.getCandidat().getId())
                    .candidatNom(candidature.getCandidat().getNom())
                    .candidatPrenom(candidature.getCandidat().getPrenom())
                    .candidatEmail(candidature.getCandidat().getEmail());
        }

        // Evaluateur
        if (candidature.getEvaluateur() != null) {
            builder.evaluateurId(candidature.getEvaluateur().getId())
                    .evaluateurNom(candidature.getEvaluateur().getNom())
                    .evaluateurPrenom(candidature.getEvaluateur().getPrenom());
        }

        // Session
        if (candidature.getSession() != null) {
            builder.sessionId(candidature.getSession().getId())
                    .sessionNom(candidature.getSession().getNom());
        }

        // InfoPerso
        if (candidature.getInfoPerso() != null) {
            builder.infoPerso(CandidatureDetailResponse.InfoPersoDto.builder()
                    .age(candidature.getInfoPerso().getAge())
                    .build());
        }

        // DernierDiplome
        if (candidature.getDernierDiplome() != null) {
            builder.dernierDiplome(CandidatureDetailResponse.DernierDiplomeDto.builder()
                    .anneeObtention(candidature.getDernierDiplome().getAnneeObtention())
                    .ecole(candidature.getDernierDiplome().getEcole())
                    .formation(candidature.getDernierDiplome().getFormation())
                    .niveauEtude(candidature.getDernierDiplome().getNiveauEtude())
                    .moyenne(candidature.getDernierDiplome().getMoyenne())
                    .build());
        }

        // AnneeEnCours
        if (candidature.getAnneeEnCours() != null) {
            builder.anneeEnCours(CandidatureDetailResponse.AnneeEnCoursDto.builder()
                    .cesure(candidature.getAnneeEnCours().getCesure())
                    .ecole(candidature.getAnneeEnCours().getEcole())
                    .formation(candidature.getAnneeEnCours().getFormation())
                    .niveauEtude(candidature.getAnneeEnCours().getNiveauEtude())
                    .build());
        }

        // Recommendations
        if (candidature.getRecommendations() != null) {
            builder.recommendations(CandidatureDetailResponse.RecommendationsDto.builder()
                    .bilanLettres(candidature.getRecommendations().getBilanLettres())
                    .labellisation(candidature.getRecommendations().getLabellisation())
                    .build());
        }

        // Niveau
        if (candidature.getNiveau() != null) {
            builder.niveau(CandidatureDetailResponse.NiveauDto.builder()
                    .rang(candidature.getNiveau().getRang())
                    .moyenne(candidature.getNiveau().getMoyenne())
                    .niveauData(candidature.getNiveau().getNiveauData())
                    .niveauDev(candidature.getNiveau().getNiveauDev())
                    .nombreAbsenceInjustifiee(candidature.getNiveau().getNombreAbsenceInjustifiee())
                    .niveauLangue(candidature.getNiveau().getNiveauLangue())
                    .scoreGlobal(candidature.getNiveau().getScoreGlobal())
                    .build());
        }

        return builder.build();
    }
}
