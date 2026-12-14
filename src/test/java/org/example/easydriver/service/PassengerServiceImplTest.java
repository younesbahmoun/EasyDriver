package org.example.easydriver.service;

import org.example.easydriver.dto.Passenger.PassengerCreateRequest;
import org.example.easydriver.dto.Passenger.PassengerResponse;
import org.example.easydriver.dto.Passenger.PassengerUpdateRequest;
import org.example.easydriver.entity.Passenger;
import org.example.easydriver.entity.User;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.PassengerMapper;
import org.example.easydriver.repository.PassengerRepository;
import org.example.easydriver.service.impl.PassengerServiceImpl;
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
import static org.mockito.Mockito.*;
import org.example.easydriver.enums.Role;
import org.example.easydriver.repository.UserRepository;
import static org.mockito.ArgumentMatchers.any;
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
@DisplayName("Passenger Service Unit Tests")
class PassengerServiceImplTest {

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PassengerMapper passengerMapper;

    @InjectMocks
    private PassengerServiceImpl passengerService;

    private Passenger passenger;
    private User mockUser; // authenticated passenger (the "new mock user")
    private PassengerResponse passengerResponse;

    private PassengerCreateRequest createRequest;
    private PassengerUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        mockUser = MockUsers.passengerUser();
        mockUser.setId(1L);

        passenger = Passenger.builder()
                .id(1L)
                .user(mockUser)
                .build();

        passengerResponse = new PassengerResponse(
                1L,
                mockUser.getFirstName(),
                mockUser.getLastName(),
                mockUser.getEmail(),
                mockUser.getPhone(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        createRequest = new PassengerCreateRequest(
                "Younes",
                "Bahmoun",
                "younes@test.com",
                "0612345678"
        );

        updateRequest = new PassengerUpdateRequest(
                "Younes Updated",
                "Bahmoun",
                "updated@test.com",
                "0612345678"
        );
    }

    // =========================
    // CREATE
    // =========================

    @Nested
    @DisplayName("Create Passenger")
    class CreateTests {

        @Test
        @DisplayName("Should create passenger successfully")
        void shouldCreatePassengerSuccessfully() {

            when(userRepository.existsByEmailIgnoreCase("younes@test.com")).thenReturn(false);

            when(passengerMapper.toUser(createRequest)).thenReturn(mockUser);

            when(userRepository.save(mockUser)).thenReturn(mockUser);

            when(passengerRepository.save(any(Passenger.class))).thenReturn(passenger);

            when(passengerMapper.toResponse(passenger)).thenReturn(passengerResponse);

            PassengerResponse result = passengerService.create(createRequest);

            assertThat(result).isEqualTo(passengerResponse);
            assertThat(mockUser.getRole()).isEqualTo(Role.PASSENGER);

            verify(userRepository).existsByEmailIgnoreCase("younes@test.com");
            verify(passengerMapper).toUser(createRequest);
            verify(userRepository).save(mockUser);
            verify(passengerRepository).save(any(Passenger.class));
            verify(passengerMapper).toResponse(passenger);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when email already exists")
        void shouldThrowExceptionWhenEmailAlreadyExists() {

            when(userRepository.existsByEmailIgnoreCase("younes@test.com")).thenReturn(true);

            assertThatThrownBy(() -> passengerService.create(createRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Passenger email already exists");

            verify(userRepository).existsByEmailIgnoreCase("younes@test.com");

            verifyNoMoreInteractions(userRepository);
            verifyNoInteractions(passengerRepository, passengerMapper);
        }
    }

    // =========================
    // GET ALL
    // =========================

    @Nested
    @DisplayName("Get All Passengers")
    class GetAllTests {

        @Test
        @DisplayName("Should return all passengers")
        void shouldReturnAllPassengers() {

            when(passengerRepository.findAll()).thenReturn(List.of(passenger));

            when(passengerMapper.toResponse(passenger)).thenReturn(passengerResponse);

            List<PassengerResponse> result = passengerService.getAll();

            assertThat(result)
                    .hasSize(1)
                    .containsExactly(passengerResponse);

            verify(passengerRepository).findAll();
            verify(passengerMapper).toResponse(passenger);
        }

        @Test
        @DisplayName("Should return empty list when no passengers exist")
        void shouldReturnEmptyListWhenNoPassengersExist() {

            when(passengerRepository.findAll()).thenReturn(List.of());

            List<PassengerResponse> result = passengerService.getAll();

            assertThat(result).isEmpty();

            verify(passengerRepository).findAll();
            verifyNoInteractions(passengerMapper);
        }
    }

    // =========================
    // GET BY ID
    // =========================

    @Nested
    @DisplayName("Get Passenger By ID")
    class GetByIdTests {

        @Test
        @DisplayName("Should return passenger when ID exists")
        void shouldReturnPassengerWhenIdExists() {

            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));

            when(passengerMapper.toResponse(passenger)).thenReturn(passengerResponse);

            PassengerResponse result = passengerService.getById(1L);

            assertThat(result).isEqualTo(passengerResponse);

            verify(passengerRepository).findById(1L);
            verify(passengerMapper).toResponse(passenger);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when ID does not exist")
        void shouldThrowExceptionWhenIdDoesNotExist() {

            when(passengerRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> passengerService.getById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Passenger not found with id: 99");

            verify(passengerRepository).findById(99L);
            verifyNoInteractions(passengerMapper);
        }
    }

    // =========================
    // GET BY EMAIL
    // =========================

    @Nested
    @DisplayName("Get Passenger By Email")
    class GetByEmailTests {

        @Test
        @DisplayName("Should return passenger when email exists")
        void shouldReturnPassengerWhenEmailExists() {

            when(passengerRepository.findByUserEmailIgnoreCase("younes@test.com")).thenReturn(Optional.of(passenger));

            when(passengerMapper.toResponse(passenger)).thenReturn(passengerResponse);

            PassengerResponse result = passengerService.getByEmail("younes@test.com");

            assertThat(result).isEqualTo(passengerResponse);

            verify(passengerRepository).findByUserEmailIgnoreCase("younes@test.com");
            verify(passengerMapper).toResponse(passenger);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when email does not exist")
        void shouldThrowExceptionWhenEmailDoesNotExist() {

            when(passengerRepository.findByUserEmailIgnoreCase("unknown@test.com")).thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    passengerService.getByEmail("unknown@test.com"))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Passenger not found with email");

            verify(passengerRepository).findByUserEmailIgnoreCase("unknown@test.com");

            verifyNoInteractions(passengerMapper);
        }
    }

    // =========================
    // UPDATE
    // =========================

    @Nested
    @DisplayName("Update Passenger")
    class UpdateTests {

        @Test
        @DisplayName("Should update passenger successfully")
        void shouldUpdatePassengerSuccessfully() {

            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));

            when(userRepository.existsByEmailIgnoreCaseAndIdNot("updated@test.com", mockUser.getId())).thenReturn(false);

            doNothing().when(passengerMapper).updateUser(updateRequest, mockUser);

            when(userRepository.save(mockUser)).thenReturn(mockUser);

            when(passengerMapper.toResponse(passenger)).thenReturn(passengerResponse);

            PassengerResponse result = passengerService.update(1L, updateRequest);

            assertThat(result).isEqualTo(passengerResponse);

            verify(passengerRepository).findById(1L);

            verify(userRepository).existsByEmailIgnoreCaseAndIdNot("updated@test.com", mockUser.getId());

            verify(passengerMapper).updateUser(updateRequest, mockUser);
            verify(userRepository).save(mockUser);
            verify(passengerMapper).toResponse(passenger);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when email belongs to another passenger")
        void shouldThrowExceptionWhenEmailAlreadyUsedByAnotherPassenger() {

            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));

            when(userRepository.existsByEmailIgnoreCaseAndIdNot("updated@test.com", mockUser.getId())).thenReturn(true);

            assertThatThrownBy(() ->
                    passengerService.update(1L, updateRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Passenger email already exists");

            verify(passengerRepository).findById(1L);

            verify(userRepository).existsByEmailIgnoreCaseAndIdNot("updated@test.com", mockUser.getId());

            verify(userRepository, never()).save(any());
            verifyNoInteractions(passengerMapper);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when passenger does not exist")
        void shouldThrowExceptionWhenPassengerDoesNotExist() {

            when(passengerRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> passengerService.update(99L, updateRequest))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(passengerRepository).findById(99L);

            verifyNoMoreInteractions(passengerRepository);
            verifyNoInteractions(userRepository, passengerMapper);
        }
    }

    // =========================
    // DELETE
    // =========================

    @Nested
    @DisplayName("Delete Passenger")
    class DeleteTests {

        @Test
        @DisplayName("Should delete passenger successfully")
        void shouldDeletePassengerSuccessfully() {

            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));

            passengerService.delete(1L);

            verify(passengerRepository).findById(1L);
            verify(passengerRepository).delete(passenger);
            verify(userRepository).delete(mockUser);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when passenger does not exist")
        void shouldThrowExceptionWhenPassengerDoesNotExist() {

            when(passengerRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> passengerService.delete(99L)).isInstanceOf(ResourceNotFoundException.class);

            verify(passengerRepository).findById(99L);
            verify(passengerRepository, never()).delete(any());
            verify(userRepository, never()).delete(any());
        }
    }
}
