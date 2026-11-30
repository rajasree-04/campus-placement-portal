package com.placement.portal.service;

import com.placement.portal.entity.Student;
import com.placement.portal.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentResumeService {
    private final StudentRepository students;
    private final ResumeStorageService storage;

    public StudentResumeService(StudentRepository students, ResumeStorageService storage) {
        this.students = students;
        this.storage = storage;
    }

    @Transactional
    public void upload(Long userId, MultipartFile file) {
        Student student = ownedProfile(userId);
        String previous = student.getResumeUrl();
        String current = storage.save(file);
        // Delete new file if DB transaction rolls back; delete old only after commit.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == TransactionSynchronization.STATUS_COMMITTED) storage.deleteQuietly(previous);
                else storage.deleteQuietly(current);
            }
        });
        student.setResumeUrl(current);
        students.saveAndFlush(student);
    }

    @Transactional(readOnly = true)
    public byte[] download(Long userId) {
        Student student = ownedProfile(userId);
        String stored = student.getResumeUrl();
        if (stored == null || stored.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No resume uploaded");
        }
        return storage.read(stored);
    }

    @Transactional
    public void delete(Long userId) {
        Student student = ownedProfile(userId);
        String old = student.getResumeUrl();
        if (old == null || old.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No resume uploaded");
        }
        student.setResumeUrl(null);
        students.saveAndFlush(student);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() { storage.deleteQuietly(old); }
        });
    }

    private Student ownedProfile(Long userId) {
        return students.findByUser_UserId(userId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Create your academic profile first"));
    }
}
