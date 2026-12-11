package com.example.demo.repository;
import com.example.demo.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides Spring Data JPA persistence for club memberships, including
 * membership checks, student and club lookups, member counts, and join-date-
 * ordered rosters.
 */
public interface GroupParticipantRepository extends JpaRepository<GroupParticipant, Long> {
    boolean existsByStudent_UserIdAndClub_ClubId(Long userId, Long clubId);
    Optional<GroupParticipant> findByStudent_UserIdAndClub_ClubId(Long userId, Long clubId);
    List<GroupParticipant> findAllByStudent_UserId(Long userId);
    List<GroupParticipant> findAllByClub_ClubIdOrderByJoinedAtAsc(Long clubId);
    long countByClub_ClubId(Long clubId);
}
