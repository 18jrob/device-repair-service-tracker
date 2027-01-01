package com.repairdesk.api;

import com.repairdesk.api.exception.GlobalExceptionHandler;
import org.springframework.security.authentication.BadCredentialsException;
import com.repairdesk.api.controller.AuthController;
import com.repairdesk.api.dto.AuthResponse;
import com.repairdesk.api.dto.RegisterRequest;
import com.repairdesk.api.entity.UserRole;
import com.repairdesk.api.service.AuthService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void registerShouldReturnCreated() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "John",
                                    "lastName": "Smith",
                                    "email": "john@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isCreated());

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    void loginShouldReturnTokenAndUserInformation() throws Exception {

        AuthResponse response = new AuthResponse(
                1L,
                "John",
                "Smith",
                "john@example.com",
                UserRole.RECEPTIONIST,
                "test-jwt-token"
        );

        when(authService.login("john@example.com", "password123"))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "john@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.role").value("RECEPTIONIST"))
                .andExpect(jsonPath("$.token").value("test-jwt-token"));

        verify(authService).login("john@example.com", "password123");
    }

    @Test
    void registerShouldRejectInvalidRequest() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "firstName": "",
                                "lastName": "Smith",
                                "email": "not-an-email",
                                "password": "123"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any(RegisterRequest.class));
    }

    @Test
    void loginShouldRejectInvalidCredentials() throws Exception {

        when(authService.login("john@example.com", "wrongPassword"))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "john@example.com",
                                "password": "wrongPassword"
                            }
                            """))
                .andExpect(status().isUnauthorized());

        verify(authService).login("john@example.com", "wrongPassword");
    }

    @Test
    void registerShouldReturnConflictWhenEmailAlreadyExists() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new IllegalArgumentException(
                        "An account with this email already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "firstName": "John",
                                "lastName": "Smith",
                                "email": "john@example.com",
                                "password": "password123"
                            }
                            """))
                .andExpect(status().isConflict());

        verify(authService).register(any(RegisterRequest.class));
    }
}