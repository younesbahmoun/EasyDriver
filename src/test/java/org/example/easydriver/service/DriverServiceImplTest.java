package org.example.easydriver.service;

import org.example.easydriver.dto.Driver.DriverCreateRequest;
import org.example.easydriver.dto.Driver.DriverResponse;
import org.example.easydriver.dto.Driver.DriverUpdateRequest;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.User;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.DriverMapper;
import org.example.easydriver.repository.DriverRepository;
import org.example.easydriver.service.impl.DriverServiceImpl;
import org.example.easydriver.support.MockUsers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.example.easydriver.enums.Role;
import org.example.easydriver.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
@DisplayName("Driver Service Unit Tests")
class DriverServiceImplTest {

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DriverMapper driverMapper;

    @InjectMocks
    private DriverServiceImpl driverService;

    private Driver driver;
    private User mockUser; // authenticated driver (the "new mock user")
    private DriverResponse driverResponse;

    @BeforeEach
    void setUp() {
        mockUser = MockUsers.driverUser();
        mockUser.setId(1L);

        driver = Driver.builder()
                .id(1L)
                .licenseNumber("LIC-123")
                .user(mockUser)
                .build();

        driverResponse = new DriverResponse(
                1L,
                mockUser.getFirstName(),
                mockUser.getLastName(),
                mockUser.getEmail(),
                mockUser.getPhone(),
                "LIC-123",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    // =========================================
    // CREATE
    // =========================================

    @Nested
    @DisplayName("Create Driver")
    class CreateTests {

        @Test
        @DisplayName("Should create driver successfully")
        void shouldCreateDriverSuccessfully() {

            DriverCreateRequest request = new DriverCreateRequest(
                    "Younes",
                    "Bahmoun",
                    "younes@test.com",
                    "0612345678",
                    "LIC-123"
            );

            when(userRepository.existsByEmailIgnoreCase("younes@test.com")).thenReturn(false);

            when(driverRepository.existsByLicenseNumber("LIC-123")).thenReturn(false);

            when(driverMapper.toUser(request)).thenReturn(mockUser);

            when(userRepository.save(mockUser)).thenReturn(mockUser);

            when(driverMapper.toEntity(request)).thenReturn(driver);

            when(driverRepository.save(driver)).thenReturn(driver);

            when(driverMapper.toResponse(driver)).thenReturn(driverResponse);

            DriverResponse result = driverService.create(request);

            assertThat(result)
                    .isNotNull()
                    .isEqualTo(driverResponse);
            assertThat(mockUser.getRole()).isEqualTo(Role.DRIVER);

            InOrder inOrder = inOrder(userRepository, driverRepository, driverMapper);

            inOrder.verify(userRepository).existsByEmailIgnoreCase("younes@test.com");

            inOrder.verify(driverRepository).existsByLicenseNumber("LIC-123");

            inOrder.verify(driverMapper).toUser(request);
            inOrder.verify(userRepository).save(mockUser);
            inOrder.verify(driverMapper).toEntity(request);
            inOrder.verify(driverRepository).save(driver);
            inOrder.verify(driverMapper).toResponse(driver);
        }

        @Test
        @DisplayName("Should reject creation when email already exists")
        void shouldRejectDuplicateEmail() {

            DriverCreateRequest request = new DriverCreateRequest(
                    "Younes",
                    "Bahmoun",
                    "younes@test.com",
                    "0612345678",
                    "LIC-123"
            );

            when(userRepository.existsByEmailIgnoreCase("younes@test.com")).thenReturn(true);

            assertThatThrownBy(() -> driverService.create(request))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Driver email already exists");

            verify(userRepository, never()).save(any());
            verify(driverRepository, never()).save(any());
            verifyNoInteractions(driverMapper);
        }

        @Test
        @DisplayName("Should reject creation when license number already exists")
        void shouldRejectDuplicateLicenseNumber() {

            DriverCreateRequest request = new DriverCreateRequest(
                    "Younes",
                    "Bahmoun",
                    "younes@test.com",
                    "0612345678",
                    "LIC-123"
            );

            when(userRepository.existsByEmailIgnoreCase("younes@test.com")).thenReturn(false);

            when(driverRepository.existsByLicenseNumber("LIC-123")).thenReturn(true);

            assertThatThrownBy(() -> driverService.create(request))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("License number already exists");

            verify(userRepository, never()).save(any());
            verify(driverRepository, never()).save(any());
            verifyNoInteractions(driverMapper);
        }
    }

    // =========================================
    // GET ALL
    // =========================================

    @Nested
    @DisplayName("Get All Drivers")
    class GetAllTests {

        @Test
        @DisplayName("Should return all drivers")
        void shouldReturnAllDrivers() {

            User secondUser = User.builder()
                    .id(2L)
                    .firstName("Salma")
                    .lastName("Test")
                    .email("salma@test.com")
                    .build();

            Driver secondDriver = Driver.builder()
                    .id(2L)
                    .licenseNumber("LIC-456")
                    .user(secondUser)
                    .build();

            DriverResponse secondResponse = mock(DriverResponse.class);

            when(driverRepository.findAll()).thenReturn(List.of(driver, secondDriver));

            when(driverMapper.toResponse(driver)).thenReturn(driverResponse);

            when(driverMapper.toResponse(secondDriver)).thenReturn(secondResponse);

            List<DriverResponse> result = driverService.getAll();

            assertThat(result)
                    .hasSize(2)
                    .containsExactly(driverResponse, secondResponse);

            verify(driverRepository).findAll();
            verify(driverMapper, times(2)).toResponse(any(Driver.class));
        }

        @Test
        @DisplayName("Should return empty list when no drivers exist")
        void shouldReturnEmptyList() {

            when(driverRepository.findAll()).thenReturn(List.of());

            List<DriverResponse> result = driverService.getAll();

            assertThat(result).isEmpty();

            verify(driverRepository).findAll();
            verifyNoInteractions(driverMapper);
        }
    }

    // =========================================
    // GET BY ID
    // =========================================

    @Nested
    @DisplayName("Get Driver By ID")
    class GetByIdTests {

        @Test
        @DisplayName("Should return driver when ID exists")
        void shouldReturnDriverById() {

            when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));

            when(driverMapper.toResponse(driver)).thenReturn(driverResponse);

            DriverResponse result = driverService.getById(1L);

            assertThat(result).isEqualTo(driverResponse);

            verify(driverRepository).findById(1L);
            verify(driverMapper).toResponse(driver);
        }

        @Test
        @DisplayName("Should throw exception when driver does not exist")
        void shouldThrowExceptionWhenDriverNotFound() {

            when(driverRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> driverService.getById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Driver not found with id: 99");

            verifyNoInteractions(driverMapper);
        }
    }

    // =========================================
    // UPDATE
    // =========================================

    @Nested
    @DisplayName("Update Driver")
    class UpdateTests {

        @Test
        @DisplayName("Should update driver successfully")
        void shouldUpdateDriverSuccessfully() {

            DriverUpdateRequest request = new DriverUpdateRequest(
                    "Updated",
                    "Name",
                    "updated@test.com",
                    "0698765432",
                    "LIC-789"
            );

            when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));

            when(userRepository.existsByEmailIgnoreCaseAndIdNot("updated@test.com", mockUser.getId())).thenReturn(false);

            when(driverRepository.existsByLicenseNumberAndIdNot("LIC-789", 1L)).thenReturn(false);

            doAnswer(invocation -> {
                mockUser.setFirstName(request.firstName());
                mockUser.setLastName(request.lastName());
                mockUser.setEmail(request.email());
                mockUser.setPhone(request.phone());
                return null;
            }).when(driverMapper).updateUser(request, mockUser);

            doAnswer(invocation -> {
                driver.setLicenseNumber(request.licenseNumber());
                return null;
            }).when(driverMapper).updateEntity(request, driver);

            when(userRepository.save(mockUser)).thenReturn(mockUser);

            when(driverRepository.save(driver)).thenReturn(driver);

            when(driverMapper.toResponse(driver)).thenReturn(driverResponse);

            DriverResponse result = driverService.update(1L, request);

            assertThat(result).isEqualTo(driverResponse);

            verify(driverMapper).updateUser(request, mockUser);
            verify(driverMapper).updateEntity(request, driver);
            verify(userRepository).save(mockUser);
            verify(driverRepository).save(driver);
            verify(driverMapper).toResponse(driver);
        }

        @Test
        @DisplayName("Should reject update when email belongs to another driver")
        void shouldRejectDuplicateEmail() {

            DriverUpdateRequest request = new DriverUpdateRequest(
                    "Younes",
                    "Bahmoun",
                    "existing@test.com",
                    "0612345678",
                    "LIC-123"
            );

            when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));

            when(userRepository.existsByEmailIgnoreCaseAndIdNot("existing@test.com", mockUser.getId())).thenReturn(true);

            assertThatThrownBy(() -> driverService.update(1L, request))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Driver email already exists");

            verify(userRepository, never()).save(any());
            verify(driverRepository, never()).save(any());
            verify(driverMapper, never()).updateUser(any(), any());
            verify(driverMapper, never()).updateEntity(any(), any());
        }

        @Test
        @DisplayName("Should reject update when license belongs to another driver")
        void shouldRejectDuplicateLicenseNumber() {

            DriverUpdateRequest request = new DriverUpdateRequest(
                    "Younes",
                    "Bahmoun",
                    "updated@test.com",
                    "0612345678",
                    "LIC-EXISTING"
            );

            when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));

            when(userRepository.existsByEmailIgnoreCaseAndIdNot("updated@test.com", mockUser.getId())).thenReturn(false);

            when(driverRepository.existsByLicenseNumberAndIdNot("LIC-EXISTING", 1L)).thenReturn(true);

            assertThatThrownBy(() -> driverService.update(1L, request))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("License number already exists");

            verify(userRepository, never()).save(any());
            verify(driverRepository, never()).save(any());
            verify(driverMapper, never()).updateUser(any(), any());
            verify(driverMapper, never()).updateEntity(any(), any());
        }
    }

    // =========================================
    // DELETE
    // =========================================

    @Nested
    @DisplayName("Delete Driver")
    class DeleteTests {

        @Test
        @DisplayName("Should delete driver successfully")
        void shouldDeleteDriverSuccessfully() {

            when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));

            driverService.delete(1L);

            verify(driverRepository).findById(1L);
            verify(driverRepository).delete(driver);
            verify(userRepository).delete(mockUser);
        }

        @Test
        @DisplayName("Should throw exception when deleting non-existing driver")
        void shouldThrowExceptionWhenDeletingNonExistingDriver() {

            when(driverRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> driverService.delete(99L)).isInstanceOf(ResourceNotFoundException.class);

            verify(driverRepository, never()).delete(any());
            verify(userRepository, never()).delete(any());
        }
    }

    // =========================================
    // SEARCH
    // =========================================

    @Nested
    @DisplayName("Search Drivers")
    class SearchTests {

        @Test
        @DisplayName("Should return paginated search results")
        void shouldReturnPaginatedSearchResults() {

            Pageable pageable = PageRequest.of(0, 10);

            Page<Driver> driverPage = new PageImpl<>(
                    List.of(driver),
                    pageable,
                    1
            );

            when(driverRepository.searchByNameOrEmail("younes", pageable)).thenReturn(driverPage);

            when(driverMapper.toResponse(driver)).thenReturn(driverResponse);

            Page<DriverResponse> result = driverService.searchByNameOrEmail("  younes  ", pageable);

            assertThat(result.getContent()).containsExactly(driverResponse);

            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getTotalPages()).isEqualTo(1);
            assertThat(result.getNumber()).isZero();

            verify(driverRepository).searchByNameOrEmail("younes", pageable);

            verify(driverMapper).toResponse(driver);
        }

        @Test
        @DisplayName("Should return empty page when no drivers match")
        void shouldReturnEmptySearchResults() {

            Pageable pageable = PageRequest.of(0, 10);

            when(driverRepository.searchByNameOrEmail("unknown", pageable)).thenReturn(Page.empty(pageable));

            Page<DriverResponse> result = driverService.searchByNameOrEmail("unknown", pageable);

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();

            verifyNoInteractions(driverMapper);
        }
    }
}
