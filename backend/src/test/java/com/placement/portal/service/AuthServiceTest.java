package com.placement.portal.service;

import com.placement.portal.dto.RegisterRequest;
import com.placement.portal.dto.LoginRequest;
import org.springframework.http.HttpStatus;
import com.placement.portal.entity.User;
import com.placement.portal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    @Test
    void registrationHashesPasswordAndForcesStudentRole() {
        UserRepository repository = mock(UserRepository.class);
        when(repository.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        AuthService service = new AuthService(repository, new BCryptPasswordEncoder(),
            mock(AuthenticationManager.class), mock(JwtEncoder.class), "campus-placement-portal", 30);
        service.register(new RegisterRequest("Asha", "ASHA@EXAMPLE.COM", "StrongPassphrase123!"));
        var captor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(repository).saveAndFlush(captor.capture());
        User stored = captor.getValue();
        assertEquals("asha@example.com", stored.getEmail());
        assertEquals(User.Role.STUDENT, stored.getRole());
        assertNotEquals("StrongPassphrase123!", stored.getPasswordHash());
        assertTrue(new BCryptPasswordEncoder().matches("StrongPassphrase123!", stored.getPasswordHash()));
    }

    @Test
    void duplicateRegistrationIsRejected() {
        UserRepository repository = mock(UserRepository.class);
        when(repository.existsByEmail("asha@example.com")).thenReturn(true);
        AuthService service = new AuthService(repository, new BCryptPasswordEncoder(),
            mock(AuthenticationManager.class), mock(JwtEncoder.class), "campus-placement-portal", 30);
        assertThrows(ResponseStatusException.class,
            () -> service.register(new RegisterRequest("Asha", "asha@example.com", "StrongPassphrase123!")));
        verify(repository, never()).saveAndFlush(any(User.class));
    }
    @Test
    void registrationRejectsMoreThan72Utf8BytesBeforeHashing() {
        UserRepository repository = mock(UserRepository.class);
        AuthService service = new AuthService(repository, new BCryptPasswordEncoder(),
            mock(AuthenticationManager.class), mock(JwtEncoder.class), "campus-placement-portal", 30);
        // 19 4-byte emoji = 76 UTF-8 bytes, despite only 38 UTF-16 chars.
        String longPassword = "🔐".repeat(19);
        var error = assertThrows(ResponseStatusException.class, () ->
            service.register(new RegisterRequest("Asha", "asha@example.test", longPassword)));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void loginRejectsOversizedPasswordWithGenericUnauthorizedResponse() {
        UserRepository repository = mock(UserRepository.class);
        AuthenticationManager manager = mock(AuthenticationManager.class);
        AuthService service = new AuthService(repository, new BCryptPasswordEncoder(),
            manager, mock(JwtEncoder.class), "campus-placement-portal", 30);
        var error = assertThrows(ResponseStatusException.class, () ->
            service.login(new LoginRequest("asha@example.test", "x".repeat(73))));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        assertEquals("Invalid email or password", error.getReason());
        verifyNoInteractions(manager);
    }
}

