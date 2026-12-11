package com.example.demo.service;

import com.example.demo.form.RegistrationForm;
import com.example.demo.model.Student;
import com.example.demo.repository.StudentRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
/**
 * Manages student registration, campus email and account validation, password
 * encoding, student lookup, and personal calendar privacy updates.
 */
@Service
public class StudentService {
    private final StudentRepository students;
    private final PasswordEncoder encoder;
    public StudentService(StudentRepository students, PasswordEncoder encoder) {
        this.students = students; this.encoder = encoder;
    }

    public static boolean isCampusEmail(String email) {
        if (email == null) return false;
        String value = email.trim().toLowerCase(Locale.ROOT);
        return value.endsWith("@csusm.edu") || value.endsWith("@cougars.csusm.edu");
    }

    @Transactional
    public Student register(RegistrationForm form) {
        if (form.getStudentId() == null || !form.getStudentId().matches("[0-9]{9}"))
            throw new IllegalArgumentException("Student ID must contain exactly 9 digits.");
        String password = form.getPassword();
        if (password == null || password.length() < 10 || password.length() > 72 ||
            !password.matches("(?s).*[A-Z].*") || !password.matches("(?s).*[0-9].*"))
            throw new IllegalArgumentException("Password must have at least 10 characters, one uppercase letter, and one number.");
        if (!password.equals(form.getConfirmPassword()))
            throw new IllegalArgumentException("Password confirmation must match.");
        String email = form.getEmail().strip().toLowerCase(Locale.ROOT);
        if (!isCampusEmail(email)) throw new IllegalArgumentException("Use your CSUSM email ending in @csusm.edu or @cougars.csusm.edu.");
        if (students.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("That email is already registered.");
        if (students.existsByStudentId(form.getStudentId())) throw new IllegalArgumentException("That student ID is already registered.");
        try {
            return students.saveAndFlush(new Student(form.getStudentId(), form.getFirstName().strip(),
                form.getLastName().strip(), email, encoder.encode(form.getPassword())));
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Email or student ID is already in use.");
        }
    }
    @Transactional
    public void setCalendarPublic(Student student, boolean publicCalendar) {
        Student target = require(student.getUserId());
        target.setCalendarPublic(publicCalendar);
        students.save(target);
    }
    @Transactional(readOnly = true)
    public Student require(Long userId) {
        return students.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
