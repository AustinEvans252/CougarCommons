package com.example.demo.repository;
import com.example.demo.model.ModerationAction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides Spring Data JPA persistence for moderation audit records and
 * retrieves them in reverse chronological order.
 */
public interface ModerationActionRepository extends JpaRepository<ModerationAction, Long> {
    List<ModerationAction> findAllByOrderByOccurredAtDesc();
}
