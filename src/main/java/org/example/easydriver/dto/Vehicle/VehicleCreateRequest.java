package org.example.easydriver.dto.Vehicle;

import jakarta.validation.constraints.*;

public record VehicleCreateRequest(

        @NotBlank(message = "{vehicle.brand.required}")
        @Size(max = 100, message = "{vehicle.brand.size}")
        String brand,

        @NotBlank(message = "{vehicle.model.required}")
        @Size(max = 100, message = "{vehicle.model.size}")
        String model,

        @NotBlank(message = "{vehicle.registrationNumber.required}")
        @Size(max = 50, message = "{vehicle.registrationNumber.size}")
        String registrationNumber,

        @NotBlank(message = "{vehicle.color.required}")
        @Size(max = 50, message = "{vehicle.color.size}")
        String color,

        @NotNull(message = "{vehicle.maxCapacity.required}")
        @Min(value = 1, message = "{vehicle.maxCapacity.min}")
        @Max(value = 8, message = "{vehicle.maxCapacity.max}")
        Integer maxCapacity,

        @NotNull(message = "{vehicle.driverId.required}")
        @Positive(message = "{vehicle.driverId.positive}")
        Long driverId

) {}
