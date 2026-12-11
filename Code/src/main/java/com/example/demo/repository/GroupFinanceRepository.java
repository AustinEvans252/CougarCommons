package com.example.demo.repository;

import com.example.demo.model.GroupFinance;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides Spring Data JPA persistence for club financial ledger entries,
 * including retrieval by club in descending transaction and creation date
 * order.
 */
public interface GroupFinanceRepository extends JpaRepository<GroupFinance, Long> {
    List<GroupFinance> findAllByClub_ClubIdOrderByOccurredOnDescCreatedAtDesc(Long clubId);
}
