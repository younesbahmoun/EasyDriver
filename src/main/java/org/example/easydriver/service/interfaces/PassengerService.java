package org.example.easydriver.service.interfaces;

import org.example.easydriver.dto.Passenger.PassengerCreateRequest;
import org.example.easydriver.dto.Passenger.PassengerResponse;
import org.example.easydriver.dto.Passenger.PassengerUpdateRequest;

import java.util.List;

public interface PassengerService {

    PassengerResponse create(PassengerCreateRequest request);

    List<PassengerResponse> getAll();

    PassengerResponse getById(Long id);

    PassengerResponse getByEmail(String email);

    PassengerResponse update(Long id, PassengerUpdateRequest request);

    void delete(Long id);
}
