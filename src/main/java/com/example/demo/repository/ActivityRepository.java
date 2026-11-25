package com.example.demo.repository;
import com.example.demo.model.Activity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findAllByOrderByStartTimeAsc();
    List<Activity> findAllByClub_ClubIdOrderByStartTimeAsc(Long clubId);
    List<Activity> findAllByCreator_UserIdOrderByStartTimeDesc(Long userId);
}
