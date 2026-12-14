package org.example.easydriver.dto.Auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterPassengerRequest(

        @NotBlank(message = "{passenger.firstName.required}")
        @Size(max = 100, message = "{passenger.firstName.size}")
        String firstName,

        @NotBlank(message = "{passenger.lastName.required}")
        @Size(max = 100, message = "{passenger.lastName.size}")
        String lastName,

        @NotBlank(message = "{passenger.email.required}")
        @Email(message = "{passenger.email.invalid}")
        @Size(max = 150, message = "{passenger.email.size}")
        String email,

        @Size(max = 20, message = "{passenger.phone.size}")
        String phone,

        @NotBlank(message = "{passenger.password.required}")
        @Size(min = 8, message = "{passenger.password.size}")
        String password

) {}
