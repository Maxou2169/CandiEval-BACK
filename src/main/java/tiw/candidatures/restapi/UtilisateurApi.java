package tiw.candidatures.restapi;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tiw.candidatures.dto.RegisterRequest;
import tiw.candidatures.dto.UpdateRoleRequest;
import tiw.candidatures.dto.UserResponse;
import tiw.candidatures.services.UtilisateurService;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurApi {

    private final UtilisateurService utilisateurService;

    @GetMapping
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    public ResponseEntity<List<UserResponse>> getAllUtilisateurs() {
        return ResponseEntity.ok(utilisateurService.getAllUtilisateurs());
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(utilisateurService.createUtilisateur(request));
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    public ResponseEntity<UserResponse> updateRole(@PathVariable Integer id,
                                                    @Valid @RequestBody UpdateRoleRequest request) {
        return ResponseEntity.ok(utilisateurService.updateRole(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_RESPONSABLE')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        utilisateurService.deleteUtilisateur(id);
        return ResponseEntity.noContent().build();
    }
}
