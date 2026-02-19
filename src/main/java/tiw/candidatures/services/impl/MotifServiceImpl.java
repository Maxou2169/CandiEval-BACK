package tiw.candidatures.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.dto.MotifRequest;
import tiw.candidatures.dto.MotifResponse;
import tiw.candidatures.models.Motif;
import tiw.candidatures.repositories.MotifRepository;
import tiw.candidatures.services.MotifService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MotifServiceImpl implements MotifService {

    private final MotifRepository motifRepository;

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
}
