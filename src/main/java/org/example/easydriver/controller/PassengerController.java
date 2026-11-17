package org.example.easydriver.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.easydriver.dto.Passenger.PassengerCreateRequest;
import org.example.easydriver.dto.Passenger.PassengerResponse;
import org.example.easydriver.dto.Passenger.PassengerUpdateRequest;
import org.example.easydriver.service.interfaces.PassengerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerService passengerService;

    @PostMapping
    public ResponseEntity<PassengerResponse> create(@Valid @RequestBody PassengerCreateRequest request) {

        PassengerResponse response = passengerService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PassengerResponse>> getAll() {

        return ResponseEntity.ok(passengerService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PassengerResponse> getById(@PathVariable Long id) {

        return ResponseEntity.ok(passengerService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<PassengerResponse> getByEmail(@RequestParam String email) {

        return ResponseEntity.ok(passengerService.getByEmail(email));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PassengerResponse> update(@PathVariable Long id, @Valid @RequestBody PassengerUpdateRequest request) {

        return ResponseEntity.ok(passengerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        passengerService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
