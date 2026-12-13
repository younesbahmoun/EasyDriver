package org.example.easydriver.dto.Auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank(message = "{auth.refreshToken.required}")
        String refreshToken
) {}
