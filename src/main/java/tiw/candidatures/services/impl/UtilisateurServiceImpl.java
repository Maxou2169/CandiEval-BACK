package tiw.candidatures.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tiw.candidatures.dto.UserResponse;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.UtilisateurService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public List<UserResponse> getAllUtilisateurs() {
        return utilisateurRepository.findAll().stream()
                .map(u -> UserResponse.builder()
                        .id(u.getId())
                        .prenom(u.getPrenom())
                        .nom(u.getNom())
                        .email(u.getEmail())
                        .roles(u.getRoles().stream()
                                .map(role -> role.getType().name())
                                .collect(Collectors.toSet()))
                        .build())
                .collect(Collectors.toList());
    }
}
