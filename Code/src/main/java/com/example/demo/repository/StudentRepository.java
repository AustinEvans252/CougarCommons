package com.example.demo.repository;
import com.example.demo.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides Spring Data JPA persistence for student accounts, including case-
 * insensitive email lookup, duplicate email and student ID checks, site role
 * counts, and name-ordered retrieval.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByStudentId(String studentId);
    long countBySiteRole(SiteRole role);
    List<Student> findAllByOrderByLastNameAscFirstNameAsc();
}
