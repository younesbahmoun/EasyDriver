package org.example.easydriver.service.interfaces;

import org.example.easydriver.dto.Driver.DriverCreateRequest;
import org.example.easydriver.dto.Driver.DriverResponse;
import org.example.easydriver.dto.Driver.DriverUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DriverService {

    DriverResponse create(DriverCreateRequest request);

    List<DriverResponse> getAll();

    DriverResponse getById(Long id);

    DriverResponse update(Long id, DriverUpdateRequest request);

    void delete(Long id);

    Page<DriverResponse> searchByNameOrEmail(String keyword, Pageable pageable);
}