package com.placement.portal.service;

import com.placement.portal.dto.*;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentProfileServiceTest {
    private StudentRepository students;
    private UserRepository users;
    private StudentProfileService service;
    private final StudentProfileRequest request = new StudentProfileRequest(
        " CSE101 ", " CSE ", new BigDecimal("8.50"), 2027);

    @BeforeEach
    void setup() {
        students = mock(StudentRepository.class);
        users = mock(UserRepository.class);
        service = new StudentProfileService(students, users);
    }

    @Test
    void refusesNonStudentAccounts() {
        when(users.findById(5L)).thenReturn(Optional.of(
            new User("Officer", "officer@example.test", "hash", User.Role.OFFICER)));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.createMine(5L, request));
        assertEquals(403, ex.getStatusCode().value());
        verify(students, never()).saveAndFlush(any());
    }

    @Test
    void rejectsDuplicateProfiles() {
        User user = new User("Asha", "asha@example.test", "hash", User.Role.STUDENT);
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(students.findByUser_UserId(1L)).thenReturn(Optional.of(
            new Student(user, "CSE101", "CSE", new BigDecimal("8.50"), 2027)));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.createMine(1L, request));
        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void readsOnlyTheAuthenticatedUsersProfile() {
        User user = new User("Asha", "asha@example.test", "hash", User.Role.STUDENT);
        Student own = new Student(user, "CSE101", "CSE", new BigDecimal("8.50"), 2027);
        when(students.findByUser_UserId(7L)).thenReturn(Optional.of(own));
        StudentProfileResponse response = service.getMine(7L);
        assertEquals("CSE101", response.rollNumber());
        verify(students).findByUser_UserId(7L);
        verify(students, never()).findById(anyLong());
    }
}
