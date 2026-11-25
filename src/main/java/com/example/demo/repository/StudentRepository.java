package com.example.demo.repository;
import com.example.demo.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByStudentId(String studentId);
    long countBySiteRole(SiteRole role);
    List<Student> findAllByOrderByLastNameAscFirstNameAsc();
}
