package com.example.demo.repository;
import com.example.demo.model.ModerationAction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ModerationActionRepository extends JpaRepository<ModerationAction, Long> {
    List<ModerationAction> findAllByOrderByOccurredAtDesc();
}
