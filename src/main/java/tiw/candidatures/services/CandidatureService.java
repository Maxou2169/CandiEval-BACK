package tiw.candidatures.services;

import tiw.candidatures.dto.*;

public interface CandidatureService {

    CandidaturePageResponse getCandidatures(
            Integer sessionId,
            Integer evaluateurId,
            String etat,
            String categorie,
            String search,
            int page,
            int size);

    CandidaturePageResponse getMyCandidatures(
            Integer sessionId,
            Integer currentUserId,
            int page,
            int size);

    CandidatureDetailResponse getCandidatureDetail(Integer candidatureId, Integer sessionId);

    CandidatureDetailResponse saveAnnotations(Integer candidatureId, AnnotationsRequest request);

    CandidatureDetailResponse categorize(Integer candidatureId, CategorizeRequest request);

    CandidatureDetailResponse transfer(Integer candidatureId, TransferRequest request);

    CandidatureDetailResponse decide(Integer candidatureId, DecisionRequest request);

    BulkCategorizeResponse bulkCategorize(BulkCategorizeRequest request);
}
