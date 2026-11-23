package org.example.easydriver.dto.Driver;

import java.time.LocalDateTime;

public record DriverResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String licenseNumber,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

