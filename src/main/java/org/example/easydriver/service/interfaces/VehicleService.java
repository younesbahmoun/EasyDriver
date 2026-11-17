package org.example.easydriver.service.interfaces;

import org.example.easydriver.dto.Vehicle.VehicleCreateRequest;
import org.example.easydriver.dto.Vehicle.VehicleResponse;
import org.example.easydriver.dto.Vehicle.VehicleUpdateRequest;

import java.util.List;

public interface VehicleService {

    VehicleResponse create(VehicleCreateRequest request);

    List<VehicleResponse> getAll();

    VehicleResponse getById(Long id);

    List<VehicleResponse> getByDriverId(Long driverId);

    VehicleResponse update(Long id, VehicleUpdateRequest request);

    void delete(Long id);
}
