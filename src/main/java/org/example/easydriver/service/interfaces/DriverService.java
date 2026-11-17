package org.example.easydriver.service.interfaces;

import org.example.easydriver.dto.driver.DriverCreateRequest;
import org.example.easydriver.dto.driver.DriverResponse;
import org.example.easydriver.dto.driver.DriverUpdateRequest;

import java.util.List;

public interface DriverService {

    DriverResponse create(DriverCreateRequest request);

    List<DriverResponse> getAll();

    DriverResponse getById(Long id);

    DriverResponse update(Long id, DriverUpdateRequest request);

    void delete(Long id);
}