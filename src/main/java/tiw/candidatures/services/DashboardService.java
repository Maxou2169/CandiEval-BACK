package tiw.candidatures.services;

import tiw.candidatures.dto.DashboardStatsResponse;
import tiw.candidatures.dto.EvaluateurWorkloadResponse;

import java.util.List;

public interface DashboardService {

    DashboardStatsResponse getDashboardStats(Integer sessionId);

    List<EvaluateurWorkloadResponse> getEvaluateursWorkload(Integer sessionId);
}
