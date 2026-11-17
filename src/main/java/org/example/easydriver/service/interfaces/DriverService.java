package org.example.easydriver.service.interfaces;

import org.example.easydriver.dto.Driver.DriverCreateRequest;
import org.example.easydriver.dto.Driver.DriverResponse;
import org.example.easydriver.dto.Driver.DriverUpdateRequest;

import java.util.List;

public interface DriverService {

    DriverResponse create(DriverCreateRequest request);

    List<DriverResponse> getAll();

    DriverResponse getById(Long id);

    DriverResponse update(Long id, DriverUpdateRequest request);

    void delete(Long id);
}