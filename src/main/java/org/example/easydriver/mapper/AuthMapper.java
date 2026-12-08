package org.example.easydriver.mapper;

import org.example.easydriver.dto.Auth.RegisterDriverRequest;
import org.example.easydriver.dto.Auth.RegisterPassengerRequest;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.Passenger;
import org.example.easydriver.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toUser(RegisterDriverRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toUser(RegisterPassengerRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Driver toDriver(RegisterDriverRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Passenger toPassenger(RegisterPassengerRequest request);
}
