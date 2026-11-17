package org.example.easydriver.mapper;


import org.example.easydriver.dto.driver.DriverCreateRequest;
import org.example.easydriver.dto.driver.DriverResponse;
import org.example.easydriver.dto.driver.DriverUpdateRequest;
import org.example.easydriver.entity.Driver;
import org.mapstruct.*;


@Mapper(componentModel = "spring")
public interface DriverMapper {

    Driver toEntity(DriverCreateRequest request);

    DriverResponse toResponse(Driver driver);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(DriverUpdateRequest request, @MappingTarget Driver driver);
}

