package com.example.demo.repository;
import com.example.demo.model.Activity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides Spring Data JPA persistence for activities and retrieves events by
 * start time, associated club, or creator.
 */
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findAllByOrderByStartTimeAsc();
    List<Activity> findAllByClub_ClubIdOrderByStartTimeAsc(Long clubId);
    List<Activity> findAllByCreator_UserIdOrderByStartTimeDesc(Long userId);
}
