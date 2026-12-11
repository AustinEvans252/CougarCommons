package com.example.demo.repository;
import com.example.demo.model.EventEnrollment;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides Spring Data JPA persistence for events saved to personal calendars,
 * including retrieval and existence checks for student and activity pairs.
 */
public interface EventEnrollmentRepository extends JpaRepository<EventEnrollment,Long> {
    List<EventEnrollment> findAllByStudent_UserId(Long userId);
    Optional<EventEnrollment> findByStudent_UserIdAndActivity_ActivityId(Long userId,Long activityId);
    boolean existsByStudent_UserIdAndActivity_ActivityId(Long userId,Long activityId);
}
