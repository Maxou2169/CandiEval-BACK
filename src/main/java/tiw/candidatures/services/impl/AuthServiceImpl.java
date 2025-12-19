package tiw.candidatures.services.impl;

import tiw.candidatures.dto.AuthResponse;
import tiw.candidatures.dto.LoginRequest;
import tiw.candidatures.dto.RegisterRequest;
import tiw.candidatures.dto.UserResponse;
import tiw.candidatures.models.Role;
import tiw.candidatures.models.RoleType;
import tiw.candidatures.models.Utilisateur;
import tiw.candidatures.repositories.RoleRepository;
import tiw.candidatures.repositories.UtilisateurRepository;
import tiw.candidatures.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tiw.candidatures.services.AuthService;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return buildAuthResponse(utilisateur, token);
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email déjà utilisé");
        }

        // Récupérer le rôle EVALUATEUR par défaut
        Role roleEvaluateur = roleRepository.findByType(RoleType.ROLE_EVALUATEUR)
                .orElseGet(() -> {
                    Role newRole = Role.builder()
                            .type(RoleType.ROLE_EVALUATEUR)
                            .description("Évaluateur de candidatures")
                            .build();
                    return roleRepository.save(newRole);
                });

        // Créer l'utilisateur
        Utilisateur utilisateur = Utilisateur.builder()
                .prenom(request.getPrenom())
                .nom(request.getNom())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(roleEvaluateur))
                .build();

        utilisateur = utilisateurRepository.save(utilisateur);

        // Authentifier et générer token
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        String token = tokenProvider.generateToken(authentication);

        return buildAuthResponse(utilisateur, token);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return UserResponse.builder()
                .id(utilisateur.getId())
                .prenom(utilisateur.getPrenom())
                .nom(utilisateur.getNom())
                .email(utilisateur.getEmail())
                .roles(utilisateur.getRoles().stream()
                        .map(role -> role.getType().name())
                        .collect(Collectors.toSet()))
                .build();
    }

    private AuthResponse buildAuthResponse(Utilisateur utilisateur, String token) {
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(utilisateur.getId())
                .email(utilisateur.getEmail())
                .prenom(utilisateur.getPrenom())
                .nom(utilisateur.getNom())
                .roles(utilisateur.getRoles().stream()
                        .map(role -> role.getType().name())
                        .collect(Collectors.toSet()))
                .build();
    }
}
