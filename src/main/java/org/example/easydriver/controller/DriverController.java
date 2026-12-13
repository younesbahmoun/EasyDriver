package org.example.easydriver.controller;

import org.example.easydriver.dto.ApiResponse;
import org.example.easydriver.dto.Driver.DriverCreateRequest;
import org.example.easydriver.dto.Driver.DriverResponse;
import org.example.easydriver.dto.Driver.DriverUpdateRequest;
import org.example.easydriver.service.interfaces.DriverService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @PostMapping
    public ResponseEntity<ApiResponse<DriverResponse>> create(
            @Valid @RequestBody DriverCreateRequest request) {

        DriverResponse response = driverService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Driver created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DriverResponse>>> getAll() {
        List<DriverResponse> response = driverService.getAll();
        return ResponseEntity
                .ok(ApiResponse.success(response, "Drivers retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> getById(@PathVariable Long id) {
        DriverResponse response = driverService.getById(id);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Driver retrieved successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody DriverUpdateRequest request) {

        DriverResponse response = driverService.update(id, request);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Driver updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        driverService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<DriverResponse>>> searchByKeyword(
            @RequestParam String keyword,
            @PageableDefault(size = 10, sort = "user.firstName", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<DriverResponse> response = driverService.searchByNameOrEmail(keyword, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Drivers search results"));
    }
}
