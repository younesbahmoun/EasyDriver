package org.example.easydriver.service;

import org.example.easydriver.dto.Auth.AuthResponse;
import org.example.easydriver.dto.Auth.RegisterDriverRequest;
import org.example.easydriver.dto.Auth.RegisterPassengerRequest;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.Passenger;
import org.example.easydriver.entity.RefreshToken;
import org.example.easydriver.entity.User;
import org.example.easydriver.enums.Role;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.mapper.AuthMapper;
import org.example.easydriver.repository.DriverRepository;
import org.example.easydriver.repository.PassengerRepository;
import org.example.easydriver.repository.UserRepository;
import org.example.easydriver.security.JwtService;
import org.example.easydriver.security.RefreshTokenService;
import org.example.easydriver.service.impl.AuthServiceImpl;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
@DisplayName("Auth Service Unit Tests")
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthMapper authMapper;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User driverUser;
    private User passengerUser;
    private Driver driver;
    private Passenger passenger;

    private RegisterDriverRequest driverRequest;
    private RegisterPassengerRequest passengerRequest;

    @BeforeEach
    void setUp() {

        driverUser = MockUsers.driverUser();
        driverUser.setId(1L);

        passengerUser = MockUsers.passengerUser();
        passengerUser.setId(2L);

        driver = Driver.builder()
                .id(10L)
                .licenseNumber("LIC-123")
                .build();

        passenger = Passenger.builder()
                .id(20L)
                .build();

        driverRequest = new RegisterDriverRequest(
                "Younes",
                "Bahmoun",
                driverUser.getEmail(),
                "0612345678",
                "LIC-123",
                "password123"
        );

        passengerRequest = new RegisterPassengerRequest(
                "Salma",
                "Test",
                passengerUser.getEmail(),
                "0698765432",
                "password123"
        );
    }

    // =========================
    // REGISTER DRIVER
    // =========================

    @Nested
    @DisplayName("Register Driver")
    class RegisterDriverTests {

        @Test
        @DisplayName("Should register driver successfully and issue JWT tokens")
        void shouldRegisterDriverSuccessfully() {

            when(userRepository.existsByEmailIgnoreCase(driverRequest.email())).thenReturn(false);
            when(driverRepository.existsByLicenseNumber(driverRequest.licenseNumber())).thenReturn(false);
            when(authMapper.toUser(driverRequest)).thenReturn(driverUser);
            when(passwordEncoder.encode(driverRequest.password())).thenReturn("encoded-password");
            when(userRepository.save(driverUser)).thenReturn(driverUser);
            when(authMapper.toDriver(driverRequest)).thenReturn(driver);
            when(driverRepository.save(driver)).thenReturn(driver);
            RefreshToken driverRefreshToken = mock(RefreshToken.class);
            when(driverRefreshToken.getToken()).thenReturn("refresh-token-driver");
            when(jwtService.generateAccessToken(driverUser)).thenReturn("access-token");
            when(refreshTokenService.createRefreshToken(driverUser)).thenReturn(driverRefreshToken);

            AuthResponse result = authService.registerDriver(driverRequest);

            assertThat(result).isNotNull();
            assertThat(result.accessToken()).isEqualTo("access-token");
            assertThat(result.refreshToken()).isNotNull();
            assertThat(result.tokenType()).isEqualTo("Bearer");
            assertThat(result.userId()).isEqualTo(1L);
            assertThat(result.email()).isEqualTo(driverUser.getEmail());
            assertThat(result.role()).isEqualTo(Role.DRIVER);

            assertThat(driverUser.getPassword()).isEqualTo("encoded-password");
            assertThat(driverUser.getRole()).isEqualTo(Role.DRIVER);
            assertThat(driver.getUser()).isEqualTo(driverUser);

            InOrder inOrder = inOrder(userRepository, driverRepository, passwordEncoder, authMapper);
            inOrder.verify(userRepository).existsByEmailIgnoreCase(driverRequest.email());
            inOrder.verify(driverRepository).existsByLicenseNumber(driverRequest.licenseNumber());
            inOrder.verify(authMapper).toUser(driverRequest);
            inOrder.verify(passwordEncoder).encode(driverRequest.password());
            inOrder.verify(userRepository).save(driverUser);
            inOrder.verify(authMapper).toDriver(driverRequest);
            inOrder.verify(driverRepository).save(driver);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when driver email already exists")
        void shouldRejectDuplicateEmail() {

            when(userRepository.existsByEmailIgnoreCase(driverRequest.email())).thenReturn(true);

            assertThatThrownBy(() -> authService.registerDriver(driverRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Email already exists");

            verify(userRepository).existsByEmailIgnoreCase(driverRequest.email());
            verify(userRepository, never()).save(any());
            verifyNoInteractions(driverRepository, passwordEncoder, authMapper);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when license number already exists")
        void shouldRejectDuplicateLicenseNumber() {

            when(userRepository.existsByEmailIgnoreCase(driverRequest.email())).thenReturn(false);
            when(driverRepository.existsByLicenseNumber(driverRequest.licenseNumber())).thenReturn(true);

            assertThatThrownBy(() -> authService.registerDriver(driverRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("License number already exists");

            verify(userRepository).existsByEmailIgnoreCase(driverRequest.email());
            verify(driverRepository).existsByLicenseNumber(driverRequest.licenseNumber());
            verify(userRepository, never()).save(any());
            verify(driverRepository, never()).save(any());
            verifyNoInteractions(passwordEncoder, authMapper);
        }
    }

    // =========================
    // REGISTER PASSENGER
    // =========================

    @Nested
    @DisplayName("Register Passenger")
    class RegisterPassengerTests {

        @Test
        @DisplayName("Should register passenger successfully and issue JWT tokens")
        void shouldRegisterPassengerSuccessfully() {

            when(userRepository.existsByEmailIgnoreCase(passengerRequest.email())).thenReturn(false);
            when(authMapper.toUser(passengerRequest)).thenReturn(passengerUser);
            when(passwordEncoder.encode(passengerRequest.password())).thenReturn("encoded-password");
            when(userRepository.save(passengerUser)).thenReturn(passengerUser);
            when(authMapper.toPassenger(passengerRequest)).thenReturn(passenger);
            when(passengerRepository.save(passenger)).thenReturn(passenger);
            RefreshToken passengerRefreshToken = mock(RefreshToken.class);
            when(passengerRefreshToken.getToken()).thenReturn("refresh-token-passenger");
            when(jwtService.generateAccessToken(passengerUser)).thenReturn("access-token");
            when(refreshTokenService.createRefreshToken(passengerUser)).thenReturn(passengerRefreshToken);

            AuthResponse result = authService.registerPassenger(passengerRequest);

            assertThat(result).isNotNull();
            assertThat(result.accessToken()).isEqualTo("access-token");
            assertThat(result.refreshToken()).isNotNull();
            assertThat(result.tokenType()).isEqualTo("Bearer");
            assertThat(result.userId()).isEqualTo(2L);
            assertThat(result.email()).isEqualTo(passengerUser.getEmail());
            assertThat(result.role()).isEqualTo(Role.PASSENGER);

            assertThat(passengerUser.getPassword()).isEqualTo("encoded-password");
            assertThat(passengerUser.getRole()).isEqualTo(Role.PASSENGER);
            assertThat(passenger.getUser()).isEqualTo(passengerUser);

            InOrder inOrder = inOrder(userRepository, passengerRepository, passwordEncoder, authMapper);
            inOrder.verify(userRepository).existsByEmailIgnoreCase(passengerRequest.email());
            inOrder.verify(authMapper).toUser(passengerRequest);
            inOrder.verify(passwordEncoder).encode(passengerRequest.password());
            inOrder.verify(userRepository).save(passengerUser);
            inOrder.verify(authMapper).toPassenger(passengerRequest);
            inOrder.verify(passengerRepository).save(passenger);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when passenger email already exists")
        void shouldRejectDuplicateEmail() {

            when(userRepository.existsByEmailIgnoreCase(passengerRequest.email())).thenReturn(true);

            assertThatThrownBy(() -> authService.registerPassenger(passengerRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Email already exists");

            verify(userRepository).existsByEmailIgnoreCase(passengerRequest.email());
            verify(userRepository, never()).save(any());
            verifyNoInteractions(passengerRepository, passwordEncoder, authMapper);
        }
    }
}
