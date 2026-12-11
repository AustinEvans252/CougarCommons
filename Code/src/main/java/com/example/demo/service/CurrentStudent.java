package com.example.demo.service;

import com.example.demo.model.Student;
import com.example.demo.repository.StudentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
/**
 * Resolves the current authenticated student from the Spring Security context
 * and provides optional or required access to that student account.
 */
@Component
public class CurrentStudent {
    private final StudentRepository students;
    public CurrentStudent(StudentRepository students) { this.students = students; }
    public Student get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
            || "anonymousUser".equals(authentication.getPrincipal())) return null;
        return students.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }
    public Student require() {
        Student student = get();
        if (student == null) throw new org.springframework.security.access.AccessDeniedException("Please sign in.");
        return student;
    }
}
