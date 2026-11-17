package org.example.easydriver.mapper;

import org.example.easydriver.dto.Vehicle.VehicleCreateRequest;
import org.example.easydriver.dto.Vehicle.VehicleResponse;
import org.example.easydriver.dto.Vehicle.VehicleUpdateRequest;
import org.example.easydriver.entity.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VehicleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "driver", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Vehicle toEntity(VehicleCreateRequest request);

    @Mapping(target = "driverId", source = "driver.id")
    VehicleResponse toResponse(Vehicle vehicle);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "driver", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(VehicleUpdateRequest request, @MappingTarget Vehicle vehicle);
}
