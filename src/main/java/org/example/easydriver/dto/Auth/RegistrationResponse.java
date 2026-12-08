package org.example.easydriver.dto.Auth;

import org.example.easydriver.enums.Role;

public record RegistrationResponse(
        Long userId,
        Long profileId,
        String email,
        Role role
) {}
