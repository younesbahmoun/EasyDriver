package org.example.easydriver.dto.Passenger;

import java.time.LocalDateTime;

public record PassengerResponse(

        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}