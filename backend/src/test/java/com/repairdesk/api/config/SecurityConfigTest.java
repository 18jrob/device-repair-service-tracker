package com.repairdesk.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SecurityConfigTest {

    @Autowired
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    @Test
    void jwtConverterShouldMapReceptionistRole() {

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .claim("sub", "john@example.com")
                .claim("roles", List.of("RECEPTIONIST"))
                .build();

        Collection<GrantedAuthority> authorities =
                jwtAuthenticationConverter.convert(jwt).getAuthorities();

        authorities.forEach(authority ->
                System.out.println("AUTHORITY: " + authority.getAuthority()));

        assertTrue(authorities.stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_RECEPTIONIST")));
        assertTrue(authorities.stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_RECEPTIONIST")));
    }

    @Test
    void jwtConverterShouldMapAdminRole() {

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .claim("sub", "admin@example.com")
                .claim("roles", List.of("ADMIN"))
                .build();

        Collection<GrantedAuthority> authorities =
                jwtAuthenticationConverter.convert(jwt).getAuthorities();

        assertTrue(authorities.stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(authorities.stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void jwtConverterShouldHandleMissingRoles() {

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .claim("sub", "john@example.com")
                .build();

        Collection<GrantedAuthority> authorities =
                jwtAuthenticationConverter.convert(jwt).getAuthorities();

        assertFalse(authorities.stream()
                .anyMatch(authority ->
                        authority.getAuthority().startsWith("ROLE_")));
    }
}