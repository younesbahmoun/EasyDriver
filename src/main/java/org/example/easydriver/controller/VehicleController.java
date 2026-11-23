package org.example.easydriver.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.easydriver.dto.Vehicle.VehicleCreateRequest;
import org.example.easydriver.dto.Vehicle.VehicleResponse;
import org.example.easydriver.dto.Vehicle.VehicleUpdateRequest;
import org.example.easydriver.service.interfaces.VehicleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody VehicleCreateRequest request) {

        VehicleResponse response = vehicleService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAll() {

        return ResponseEntity.ok(vehicleService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getById(@PathVariable Long id) {

        return ResponseEntity.ok(vehicleService.getById(id));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<VehicleResponse>> getByDriverId(@PathVariable Long driverId) {

        return ResponseEntity.ok(vehicleService.getByDriverId(driverId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> update(@PathVariable Long id, @Valid @RequestBody VehicleUpdateRequest request) {

        return ResponseEntity.ok(vehicleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        vehicleService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
