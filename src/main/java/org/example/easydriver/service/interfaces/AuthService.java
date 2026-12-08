package org.example.easydriver.service.interfaces;

import org.example.easydriver.dto.Auth.RegisterDriverRequest;
import org.example.easydriver.dto.Auth.RegisterPassengerRequest;
import org.example.easydriver.dto.Auth.RegistrationResponse;

public interface AuthService {

    RegistrationResponse registerDriver(RegisterDriverRequest request);

    RegistrationResponse registerPassenger(RegisterPassengerRequest request);
}
