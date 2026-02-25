package tiw.candidatures.services;

import tiw.candidatures.dto.RegisterRequest;
import tiw.candidatures.dto.UpdateRoleRequest;
import tiw.candidatures.dto.UserResponse;

import java.util.List;

public interface UtilisateurService {

    List<UserResponse> getAllUtilisateurs();

    UserResponse createUtilisateur(RegisterRequest request);

    UserResponse updateRole(Integer id, UpdateRoleRequest request);

    void deleteUtilisateur(Integer id);
}
