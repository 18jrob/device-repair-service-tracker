package com.repairdesk.api.service;

import com.repairdesk.api.dto.AuthResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.core.Authentication;
import com.repairdesk.api.dto.RegisterRequest;
import com.repairdesk.api.entity.User;
import com.repairdesk.api.entity.UserRole;
import com.repairdesk.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setFirstName("John");
        registerRequest.setLastName("Smith");
        registerRequest.setEmail("john@example.com");
        registerRequest.setPassword("password123");
    }

    @Test
    void registerShouldSaveNewUserWithHashedPassword() {

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = authService.register(registerRequest);

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals("hashedPassword", result.getPasswordHash());
        assertNotEquals("password123", result.getPasswordHash());
        assertEquals(UserRole.RECEPTIONIST, result.getRole());
        assertTrue(result.isActive());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerShouldRejectDuplicateEmail() {

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> authService.register(registerRequest));

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void registerShouldCheckEmailBeforeSavingUser() {

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        authService.register(registerRequest);

        verify(userRepository).existsByEmail("john@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void loginShouldReturnAuthResponseWithToken() {

        User user = new User();
        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Smith");
        user.setEmail("john@example.com");
        user.setPasswordHash("hashedPassword");
        user.setRole(UserRole.RECEPTIONIST);
        user.setActive(true);

        when(userRepository.findByEmail("john@example.com"))
                .thenReturn(java.util.Optional.of(user));

        when(jwtEncoder.encode(any()))
                .thenReturn(new org.springframework.security.oauth2.jwt
                        .Jwt("test-token", java.time.Instant.now(),
                        java.time.Instant.now().plusSeconds(3600),
                        java.util.Map.of("alg", "HS256"),
                        java.util.Map.of("sub", "john@example.com")));

        AuthResponse response = authService.login(
                "john@example.com", "password123");

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John", response.getFirstName());
        assertEquals("john@example.com", response.getEmail());
        assertEquals(UserRole.RECEPTIONIST, response.getRole());
        assertEquals("test-token", response.getToken());

        verify(authenticationManager).authenticate(any());
        verify(jwtEncoder).encode(any());
    }

    @Test
    void loginShouldRejectInvalidCredentials() {

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(
                        "john@example.com", "wrongPassword"));

        verify(userRepository, never()).findByEmail(anyString());
        verify(jwtEncoder, never()).encode(any());
    }

    @Test
    void loginShouldRejectInactiveUser() {

        when(authenticationManager.authenticate(any()))
                .thenThrow(new org.springframework.security.authentication.DisabledException(
                        "User account is disabled"));

        assertThrows(
                org.springframework.security.authentication.DisabledException.class,
                () -> authService.login(
                        "john@example.com", "password123")
        );

        verify(userRepository, never()).findByEmail(anyString());
        verify(jwtEncoder, never()).encode(any());
    }
}