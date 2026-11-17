package org.example.easydriver.dto.driver;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record DriverUpdateRequest(

        @NotBlank(message = "{driver.firstName.required}")
        @Size(max = 100, message = "{driver.firstName.size}")
        String firstName,

        @NotBlank(message = "{driver.lastName.required}")
        @Size(max = 100, message = "{driver.lastName.size}")
        String lastName,

        @NotBlank(message = "{driver.email.required}")
        @Email(message = "{driver.email.invalid}")
        @Size(max = 150, message = "{driver.email.size}")
        String email,

        @Size(max = 20, message = "{driver.phone.size}")
        String phone,

        @NotBlank(message = "{driver.licenseNumber.required}")
        @Size(max = 50, message = "{driver.licenseNumber.size}")
        String licenseNumber

) {}


