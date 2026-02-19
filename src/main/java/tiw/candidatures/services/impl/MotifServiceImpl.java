package tiw.candidatures.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.dto.MotifRequest;
import tiw.candidatures.dto.MotifResponse;
import tiw.candidatures.models.Motif;
import tiw.candidatures.models.SessionEvaluation;
import tiw.candidatures.repositories.MotifRepository;
import tiw.candidatures.repositories.SessionEvaluationRepository;
import tiw.candidatures.services.MotifService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MotifServiceImpl implements MotifService {

    private final MotifRepository motifRepository;
    private final SessionEvaluationRepository sessionEvaluationRepository;

    @Override
    public List<MotifResponse> getAllMotifs() {
        return motifRepository.findAll().stream()
                .map(MotifResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MotifResponse createMotif(MotifRequest request) {
        Motif motif = new Motif();
        motif.setDescription(request.getDescription());
        return MotifResponse.from(motifRepository.save(motif));
    }

    @Override
    @Transactional
    public void deleteMotif(Integer id) {
        if (!motifRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Motif non trouvé: " + id);
        }
        motifRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void addMotifToSession(Integer sessionId, Integer motifId) {
        SessionEvaluation session = sessionEvaluationRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session non trouvée: " + sessionId));
        Motif motif = motifRepository.findById(motifId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Motif non trouvé: " + motifId));
        session.getMotifs().add(motif);
        sessionEvaluationRepository.save(session);
    }

    @Override
    @Transactional
    public void removeMotifFromSession(Integer sessionId, Integer motifId) {
        SessionEvaluation session = sessionEvaluationRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session non trouvée: " + sessionId));
        Motif motif = motifRepository.findById(motifId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Motif non trouvé: " + motifId));
        session.getMotifs().remove(motif);
        sessionEvaluationRepository.save(session);
    }

    @Override
    public List<MotifResponse> getMotifsForSession(Integer sessionId) {
        SessionEvaluation session = sessionEvaluationRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session non trouvée: " + sessionId));
        return session.getMotifs().stream()
                .map(MotifResponse::from)
                .collect(Collectors.toList());
    }
}
