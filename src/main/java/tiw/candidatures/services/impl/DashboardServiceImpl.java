package tiw.candidatures.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tiw.candidatures.dto.DashboardStatsResponse;
import tiw.candidatures.dto.EvaluateurWorkloadResponse;
import tiw.candidatures.models.SessionEvaluation;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.CandidatureRepository;
import tiw.candidatures.repositories.SessionEvaluationRepository;
import tiw.candidatures.services.DashboardService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final CandidatureRepository candidatureRepository;
    private final SessionEvaluationRepository sessionEvaluationRepository;

    @Override
    public DashboardStatsResponse getDashboardStats(Integer sessionId) {
        SessionEvaluation session = sessionEvaluationRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session non trouvée: " + sessionId));

        long totalCandidatures = candidatureRepository.countBySessionId(sessionId);
        long evaluatedCount = candidatureRepository.countBySessionIdAndEtat(sessionId, "EVALUEE");
        long categorizedCount = candidatureRepository.countCategorizedBySessionId(sessionId);
        long pendingCount = candidatureRepository.countBySessionIdAndEtat(sessionId, "EN_ATTENTE");

        double evaluatedPercentage = totalCandidatures > 0
                ? (evaluatedCount * 100.0) / totalCandidatures : 0.0;
        double categorizedPercentage = totalCandidatures > 0
                ? (categorizedCount * 100.0) / totalCandidatures : 0.0;
        double pendingPercentage = totalCandidatures > 0
                ? (pendingCount * 100.0) / totalCandidatures : 0.0;

        List<EvaluateurWorkloadResponse> evaluateursWorkload = getEvaluateursWorkload(sessionId);

        return DashboardStatsResponse.builder()
                .sessionId(sessionId)
                .sessionNom(session.getNom())
                .totalCandidatures(totalCandidatures)
                .evaluatedCount(evaluatedCount)
                .evaluatedPercentage(Math.round(evaluatedPercentage * 100.0) / 100.0)
                .categorizedCount(categorizedCount)
                .categorizedPercentage(Math.round(categorizedPercentage * 100.0) / 100.0)
                .pendingCount(pendingCount)
                .pendingPercentage(Math.round(pendingPercentage * 100.0) / 100.0)
                .evaluateursWorkload(evaluateursWorkload)
                .build();
    }

    @Override
    public DashboardStatsResponse getDashboardStatsForEvaluateur(Integer sessionId, Integer evaluateurId) {
        SessionEvaluation session = sessionEvaluationRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session non trouvée: " + sessionId));

        long totalCandidatures = candidatureRepository.countBySessionIdAndEvaluateurId(sessionId, evaluateurId);
        long evaluatedCount = candidatureRepository.countBySessionIdAndEvaluateurIdAndEtat(sessionId, evaluateurId, "EVALUEE");
        long categorizedCount = candidatureRepository.countCategorizedBySessionIdAndEvaluateurId(sessionId, evaluateurId);
        long pendingCount = candidatureRepository.countBySessionIdAndEvaluateurIdAndEtat(sessionId, evaluateurId, "EN_ATTENTE");

        double evaluatedPercentage = totalCandidatures > 0 ? (evaluatedCount * 100.0) / totalCandidatures : 0.0;
        double categorizedPercentage = totalCandidatures > 0 ? (categorizedCount * 100.0) / totalCandidatures : 0.0;
        double pendingPercentage = totalCandidatures > 0 ? (pendingCount * 100.0) / totalCandidatures : 0.0;

        return DashboardStatsResponse.builder()
                .sessionId(sessionId)
                .sessionNom(session.getNom())
                .totalCandidatures(totalCandidatures)
                .evaluatedCount(evaluatedCount)
                .evaluatedPercentage(Math.round(evaluatedPercentage * 100.0) / 100.0)
                .categorizedCount(categorizedCount)
                .categorizedPercentage(Math.round(categorizedPercentage * 100.0) / 100.0)
                .pendingCount(pendingCount)
                .pendingPercentage(Math.round(pendingPercentage * 100.0) / 100.0)
                .evaluateursWorkload(null)
                .build();
    }

    @Override
    public List<EvaluateurWorkloadResponse> getEvaluateursWorkload(Integer sessionId) {
        SessionEvaluation session = sessionEvaluationRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session non trouvée: " + sessionId));

        List<EvaluateurWorkloadResponse> workloadList = new ArrayList<>();

        if (session.getEvaluateurs() != null) {
            for (Utilisateur evaluateur : session.getEvaluateurs()) {
                long assignedCount = candidatureRepository.countBySessionIdAndEvaluateurId(
                        sessionId, evaluateur.getId());
                long treatedCount = candidatureRepository.countTreatedByEvaluateur(
                        sessionId, evaluateur.getId());

                double progressionPercentage = assignedCount > 0
                        ? (treatedCount * 100.0) / assignedCount : 0.0;

                workloadList.add(EvaluateurWorkloadResponse.builder()
                        .evaluateurId(evaluateur.getId())
                        .nom(evaluateur.getNom())
                        .prenom(evaluateur.getPrenom())
                        .assignedCount(assignedCount)
                        .treatedCount(treatedCount)
                        .progressionPercentage(Math.round(progressionPercentage * 100.0) / 100.0)
                        .build());
            }
        }

        return workloadList;
    }
}
