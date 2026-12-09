package org.example.easydriver.service.interfaces;

import org.example.easydriver.dto.Auth.*;
import org.springframework.transaction.annotation.Transactional;

public interface AuthService {

    RegistrationResponse registerDriver(RegisterDriverRequest request);

    RegistrationResponse registerPassenger(RegisterPassengerRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);
}
