package tiw.candidatures.services;

import tiw.candidatures.dto.AuthResponse;
import tiw.candidatures.dto.LoginRequest;
import tiw.candidatures.dto.RegisterRequest;
import tiw.candidatures.dto.UserResponse;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse register(RegisterRequest request);

    UserResponse getCurrentUser(String email);
}
