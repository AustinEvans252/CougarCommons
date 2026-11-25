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
    @Transactional(readOnly = true)
    public Student require(Long userId) {
        return students.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
