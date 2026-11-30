package com.placement.portal.service;

import com.placement.portal.dto.StudentProfileRequest;
import com.placement.portal.dto.StudentProfileResponse;
import com.placement.portal.entity.Student;
import com.placement.portal.entity.User;
import com.placement.portal.repository.StudentRepository;
import com.placement.portal.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentProfileService {
    private final StudentRepository students;
    private final UserRepository users;

    public StudentProfileService(StudentRepository students, UserRepository users) {
        this.students = students;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getMine(Long authenticatedUserId) {
        Student student = students.findByUser_UserId(authenticatedUserId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Create your student profile first"));
        return response(student);
    }

    @Transactional
    public StudentProfileResponse createMine(Long authenticatedUserId,
                                             StudentProfileRequest request) {
        User user = getStudentUser(authenticatedUserId);
        if (students.findByUser_UserId(authenticatedUserId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Profile already exists; use PUT to update");
        }
        Student student = new Student(user, clean(request.rollNumber()),
            clean(request.branch()), request.cgpa(), request.graduationYear());
        return save(student);
    }

    @Transactional
    public StudentProfileResponse updateMine(Long authenticatedUserId,
                                             StudentProfileRequest request) {
        getStudentUser(authenticatedUserId);
        Student student = students.findByUser_UserId(authenticatedUserId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Create your student profile first"));
        student.update(clean(request.rollNumber()), clean(request.branch()),
            request.cgpa(), request.graduationYear());
        return save(student);
    }

    private User getStudentUser(Long userId) {
        User user = users.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (user.getRole() != User.Role.STUDENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student account required");
        }
        return user;
    }

    private String clean(String value) { return value.trim(); }

    private StudentProfileResponse save(Student student) {
        try {
            return response(students.saveAndFlush(student));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Profile data conflicts with an existing record (check roll number)");
        }
    }

    private StudentProfileResponse response(Student student) {
        User user = student.getUser();
        return new StudentProfileResponse(student.getStudentId(), user.getUserId(),
            user.getFullName(), user.getEmail(), student.getRollNumber(),
            student.getBranch(), student.getCgpa(), student.getGraduationYear(),
            student.getResumeUrl());
    }
}
