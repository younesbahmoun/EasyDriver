package org.example.easydriver.service;

import org.example.easydriver.dto.Vehicle.VehicleCreateRequest;
import org.example.easydriver.dto.Vehicle.VehicleResponse;
import org.example.easydriver.dto.Vehicle.VehicleUpdateRequest;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.User;
import org.example.easydriver.entity.Vehicle;
import org.example.easydriver.exception.BusinessRuleException;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.VehicleMapper;
import org.example.easydriver.repository.DriverRepository;
import org.example.easydriver.repository.TripRepository;
import org.example.easydriver.repository.VehicleRepository;
import org.example.easydriver.service.impl.VehicleServiceImpl;
import org.example.easydriver.support.MockUsers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
@DisplayName("Vehicle Service Unit Tests")
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private TripRepository tripRepository;

    @Mock
    private VehicleMapper vehicleMapper;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private User mockUser;
    private Driver driver;
    private Vehicle vehicle;
    private VehicleResponse vehicleResponse;

    private VehicleCreateRequest createRequest;
    private VehicleUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {

        mockUser = MockUsers.driverUser();
        mockUser.setId(1L);

        driver = Driver.builder()
                .id(1L)
                .licenseNumber("LIC-123")
                .user(mockUser)
                .build();

        vehicle = Vehicle.builder()
                .id(1L)
                .brand("Toyota")
                .model("Corolla")
                .registrationNumber("12345-A-6")
                .color("White")
                .maxCapacity(4)
                .driver(driver)
                .build();

        vehicleResponse = new VehicleResponse(
                1L,
                "Toyota",
                "Corolla",
                "12345-A-6",
                "White",
                4,
                1L,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        createRequest = new VehicleCreateRequest(
                "Toyota",
                "Corolla",
                "12345-A-6",
                "White",
                4,
                1L
        );

        updateRequest = new VehicleUpdateRequest(
                "Dacia",
                "Logan",
                "67890-B-6",
                "Black",
                5
        );
    }

    // =========================
    // CREATE
    // =========================

    @Nested
    @DisplayName("Create Vehicle")
    class CreateTests {

        @Test
        @DisplayName("Should create vehicle successfully")
        void shouldCreateVehicleSuccessfully() {

            when(vehicleRepository.existsByRegistrationNumberIgnoreCase(
                    createRequest.registrationNumber()))
                    .thenReturn(false);

            when(driverRepository.findById(1L))
                    .thenReturn(Optional.of(driver));

            when(vehicleMapper.toEntity(createRequest))
                    .thenReturn(vehicle);

            when(vehicleRepository.save(vehicle))
                    .thenReturn(vehicle);

            when(vehicleMapper.toResponse(vehicle))
                    .thenReturn(vehicleResponse);

            VehicleResponse result = vehicleService.create(createRequest);

            assertThat(result).isEqualTo(vehicleResponse);

            assertThat(vehicle.getDriver()).isEqualTo(driver);

            verify(vehicleRepository)
                    .existsByRegistrationNumberIgnoreCase(
                            createRequest.registrationNumber());

            verify(driverRepository).findById(1L);
            verify(vehicleMapper).toEntity(createRequest);
            verify(vehicleRepository).save(vehicle);
            verify(vehicleMapper).toResponse(vehicle);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when registration number already exists")
        void shouldThrowExceptionWhenRegistrationNumberExists() {

            when(vehicleRepository.existsByRegistrationNumberIgnoreCase(
                    createRequest.registrationNumber()))
                    .thenReturn(true);

            assertThatThrownBy(() -> vehicleService.create(createRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining(
                            "Vehicle registration number already exists");

            verify(vehicleRepository)
                    .existsByRegistrationNumberIgnoreCase(
                            createRequest.registrationNumber());

            verifyNoMoreInteractions(vehicleRepository);
            verifyNoInteractions(driverRepository, vehicleMapper);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when driver does not exist")
        void shouldThrowExceptionWhenDriverDoesNotExist() {

            when(vehicleRepository.existsByRegistrationNumberIgnoreCase(
                    createRequest.registrationNumber()))
                    .thenReturn(false);

            when(driverRepository.findById(1L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> vehicleService.create(createRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Driver not found with id: 1");

            verify(vehicleRepository)
                    .existsByRegistrationNumberIgnoreCase(
                            createRequest.registrationNumber());

            verify(driverRepository).findById(1L);

            verifyNoInteractions(vehicleMapper);
            verify(vehicleRepository, never()).save(any());
        }
    }

    // =========================
    // GET ALL
    // =========================

    @Nested
    @DisplayName("Get All Vehicles")
    class GetAllTests {

        @Test
        @DisplayName("Should return all vehicles")
        void shouldReturnAllVehicles() {

            when(vehicleRepository.findAll()).thenReturn(List.of(vehicle));

            when(vehicleMapper.toResponse(vehicle)).thenReturn(vehicleResponse);

            List<VehicleResponse> result = vehicleService.getAll();

            assertThat(result)
                    .hasSize(1)
                    .containsExactly(vehicleResponse);

            verify(vehicleRepository).findAll();
            verify(vehicleMapper).toResponse(vehicle);
        }

        @Test
        @DisplayName("Should return empty list when no vehicles exist")
        void shouldReturnEmptyListWhenNoVehiclesExist() {

            when(vehicleRepository.findAll())
                    .thenReturn(List.of());

            List<VehicleResponse> result = vehicleService.getAll();

            assertThat(result).isEmpty();

            verify(vehicleRepository).findAll();
            verifyNoInteractions(vehicleMapper);
        }
    }

    // =========================
    // GET BY ID
    // =========================

    @Nested
    @DisplayName("Get Vehicle By ID")
    class GetByIdTests {

        @Test
        @DisplayName("Should return vehicle when ID exists")
        void shouldReturnVehicleWhenIdExists() {

            when(vehicleRepository.findById(1L))
                    .thenReturn(Optional.of(vehicle));

            when(vehicleMapper.toResponse(vehicle))
                    .thenReturn(vehicleResponse);

            VehicleResponse result = vehicleService.getById(1L);

            assertThat(result).isEqualTo(vehicleResponse);

            verify(vehicleRepository).findById(1L);
            verify(vehicleMapper).toResponse(vehicle);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when vehicle does not exist")
        void shouldThrowExceptionWhenVehicleDoesNotExist() {

            when(vehicleRepository.findById(99L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> vehicleService.getById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Vehicle not found with id: 99");

            verify(vehicleRepository).findById(99L);
            verifyNoInteractions(vehicleMapper);
        }
    }

    // =========================
    // GET BY DRIVER ID
    // =========================

    @Nested
    @DisplayName("Get Vehicles By Driver ID")
    class GetByDriverIdTests {

        @Test
        @DisplayName("Should return driver's vehicles")
        void shouldReturnDriversVehicles() {

            when(driverRepository.findById(1L))
                    .thenReturn(Optional.of(driver));

            when(vehicleRepository.findByDriverId(1L))
                    .thenReturn(List.of(vehicle));

            when(vehicleMapper.toResponse(vehicle))
                    .thenReturn(vehicleResponse);

            List<VehicleResponse> result =
                    vehicleService.getByDriverId(1L);

            assertThat(result)
                    .hasSize(1)
                    .containsExactly(vehicleResponse);

            verify(driverRepository).findById(1L);
            verify(vehicleRepository).findByDriverId(1L);
            verify(vehicleMapper).toResponse(vehicle);
        }

        @Test
        @DisplayName("Should return empty list when driver has no vehicles")
        void shouldReturnEmptyListWhenDriverHasNoVehicles() {

            when(driverRepository.findById(1L))
                    .thenReturn(Optional.of(driver));

            when(vehicleRepository.findByDriverId(1L))
                    .thenReturn(List.of());

            List<VehicleResponse> result =
                    vehicleService.getByDriverId(1L);

            assertThat(result).isEmpty();

            verify(driverRepository).findById(1L);
            verify(vehicleRepository).findByDriverId(1L);
            verifyNoInteractions(vehicleMapper);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when driver does not exist")
        void shouldThrowExceptionWhenDriverDoesNotExist() {

            when(driverRepository.findById(99L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> vehicleService.getByDriverId(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Driver not found with id: 99");

            verify(driverRepository).findById(99L);
            verifyNoInteractions(vehicleMapper);

            verify(vehicleRepository, never()).findByDriverId(any());
        }
    }

    // =========================
    // UPDATE
    // =========================

    @Nested
    @DisplayName("Update Vehicle")
    class UpdateTests {

        @Test
        @DisplayName("Should update vehicle successfully")
        void shouldUpdateVehicleSuccessfully() {

            when(vehicleRepository.findById(1L))
                    .thenReturn(Optional.of(vehicle));

            when(vehicleRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(
                    updateRequest.registrationNumber(), 1L))
                    .thenReturn(false);

            when(vehicleRepository.save(vehicle))
                    .thenReturn(vehicle);

            when(vehicleMapper.toResponse(vehicle))
                    .thenReturn(vehicleResponse);

            doNothing().when(vehicleMapper)
                    .updateEntity(updateRequest, vehicle);

            VehicleResponse result =
                    vehicleService.update(1L, updateRequest);

            assertThat(result).isEqualTo(vehicleResponse);

            verify(vehicleRepository).findById(1L);

            verify(vehicleRepository)
                    .existsByRegistrationNumberIgnoreCaseAndIdNot(
                            updateRequest.registrationNumber(), 1L);

            verify(vehicleMapper).updateEntity(updateRequest, vehicle);
            verify(vehicleRepository).save(vehicle);
            verify(vehicleMapper).toResponse(vehicle);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when registration number belongs to another vehicle")
        void shouldThrowExceptionWhenRegistrationNumberAlreadyUsed() {

            when(vehicleRepository.findById(1L))
                    .thenReturn(Optional.of(vehicle));

            when(vehicleRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(
                    updateRequest.registrationNumber(), 1L))
                    .thenReturn(true);

            assertThatThrownBy(() ->
                    vehicleService.update(1L, updateRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining(
                            "Vehicle registration number already exists");

            verify(vehicleRepository).findById(1L);

            verify(vehicleRepository)
                    .existsByRegistrationNumberIgnoreCaseAndIdNot(
                            updateRequest.registrationNumber(), 1L);

            verifyNoInteractions(vehicleMapper);
            verify(vehicleRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when vehicle does not exist")
        void shouldThrowExceptionWhenVehicleDoesNotExist() {

            when(vehicleRepository.findById(99L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    vehicleService.update(99L, updateRequest))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(vehicleRepository).findById(99L);

            verifyNoMoreInteractions(vehicleRepository);
            verifyNoInteractions(vehicleMapper);
        }
    }

    // =========================
    // DELETE
    // =========================

    @Nested
    @DisplayName("Delete Vehicle")
    class DeleteTests {

        @Test
        @DisplayName("Should delete vehicle successfully when no trips are associated")
        void shouldDeleteVehicleSuccessfully() {

            when(vehicleRepository.findById(1L))
                    .thenReturn(Optional.of(vehicle));

            when(tripRepository.existsByVehicleId(1L))
                    .thenReturn(false);

            vehicleService.delete(1L);

            verify(vehicleRepository).findById(1L);
            verify(tripRepository).existsByVehicleId(1L);
            verify(vehicleRepository).delete(vehicle);
        }

        @Test
        @DisplayName("Should throw BusinessRuleException when vehicle has associated trips")
        void shouldThrowExceptionWhenVehicleHasTrips() {

            when(vehicleRepository.findById(1L))
                    .thenReturn(Optional.of(vehicle));

            when(tripRepository.existsByVehicleId(1L))
                    .thenReturn(true);

            assertThatThrownBy(() -> vehicleService.delete(1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining(
                            "Cannot delete vehicle because it is associated with one or more trips");

            verify(vehicleRepository).findById(1L);
            verify(tripRepository).existsByVehicleId(1L);

            verify(vehicleRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when vehicle does not exist")
        void shouldThrowExceptionWhenVehicleDoesNotExist() {

            when(vehicleRepository.findById(99L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> vehicleService.delete(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Vehicle not found with id: 99");

            verify(vehicleRepository).findById(99L);

            verifyNoInteractions(tripRepository);
            verify(vehicleRepository, never()).delete(any());
        }
    }
}
