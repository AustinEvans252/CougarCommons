package com.example.demo.repository;

import com.example.demo.model.GroupFinance;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupFinanceRepository extends JpaRepository<GroupFinance, Long> {
    List<GroupFinance> findAllByClub_ClubIdOrderByOccurredOnDescCreatedAtDesc(Long clubId);
}
