package tiw.candidatures.services;

import tiw.candidatures.dto.MotifRequest;
import tiw.candidatures.dto.MotifResponse;

import java.util.List;

public interface MotifService {

    List<MotifResponse> getAllMotifs();

    MotifResponse createMotif(MotifRequest request);

    void deleteMotif(Integer id);

    void addMotifToSession(Integer sessionId, Integer motifId);

    void removeMotifFromSession(Integer sessionId, Integer motifId);

    List<MotifResponse> getMotifsForSession(Integer sessionId);
}
