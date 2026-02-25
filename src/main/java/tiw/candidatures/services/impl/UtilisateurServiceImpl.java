package tiw.candidatures.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tiw.candidatures.dto.RegisterRequest;
import tiw.candidatures.dto.UpdateRoleRequest;
import tiw.candidatures.dto.UserResponse;
import tiw.candidatures.models.Role;
import tiw.candidatures.models.RoleType;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.CandidatureRepository;
import tiw.candidatures.repositories.RoleRepository;
import tiw.candidatures.repositories.SessionEvaluateurRepository;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.services.UtilisateurService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final CandidatureRepository candidatureRepository;
    private final SessionEvaluateurRepository sessionEvaluateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserResponse> getAllUtilisateurs() {
        return utilisateurRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse createUtilisateur(RegisterRequest request) {
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un utilisateur avec cet email existe déjà");
        }
        Role roleEvaluateur = roleRepository.findByType(RoleType.ROLE_EVALUATEUR)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Rôle EVALUATEUR introuvable"));

        Utilisateur utilisateur = Utilisateur.builder()
                .prenom(request.getPrenom())
                .nom(request.getNom())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .roles(new HashSet<>(Set.of(roleEvaluateur)))
                .build();

        return toResponse(utilisateurRepository.save(utilisateur));
    }

    @Override
    @Transactional
    public UserResponse updateRole(Integer id, UpdateRoleRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        RoleType roleType;
        try {
            roleType = RoleType.valueOf(request.getRole());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rôle invalide : " + request.getRole());
        }

        Role role = roleRepository.findByType(roleType)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Rôle introuvable : " + request.getRole()));

        utilisateur.getRoles().clear();
        utilisateur.getRoles().add(role);
        return toResponse(utilisateurRepository.save(utilisateur));
    }

    @Override
    @Transactional
    public void deleteUtilisateur(Integer id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable");
        }
        sessionEvaluateurRepository.deleteByUserId(id);
        candidatureRepository.detachEvaluateur(id);
        utilisateurRepository.deleteById(id);
    }

    private UserResponse toResponse(Utilisateur u) {
        return UserResponse.builder()
                .id(u.getId())
                .prenom(u.getPrenom())
                .nom(u.getNom())
                .email(u.getEmail())
                .roles(u.getRoles().stream()
                        .map(role -> role.getType().name())
                        .collect(Collectors.toSet()))
                .build();
    }
}
