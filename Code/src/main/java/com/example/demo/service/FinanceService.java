package com.example.demo.service;

import com.example.demo.form.FinanceEntryForm;
import com.example.demo.model.*;
import com.example.demo.repository.GroupFinanceRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 * Manages club-scoped financial ledgers, calculates income minus expenses, and
 * validates and records financial entries for authorized club managers.
 */
@Service
public class FinanceService {
    private final GroupFinanceRepository records;
    private final ClubService clubs;
    public FinanceService(GroupFinanceRepository records, ClubService clubs) {
        this.records=records; this.clubs=clubs;
    }
    @Transactional(readOnly=true)
    public List<GroupFinance> ledger(Student actor, Long clubId) {
        requireManager(actor,clubId);
        return records.findAllByClub_ClubIdOrderByOccurredOnDescCreatedAtDesc(clubId);
    }
    @Transactional(readOnly=true)
    public BigDecimal balance(Student actor, Long clubId) {
        return ledger(actor,clubId).stream().map(e -> e.getEntryType()==GroupFinance.EntryType.INCOME
            ? e.getAmount() : e.getAmount().negate()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    @Transactional
    public void addEntry(Student actor, Long clubId, FinanceEntryForm form) {
        requireManager(actor,clubId);
        if (form.getEntryType()==null || form.getAmount()==null || form.getAmount().signum()<=0 ||
            form.getAmount().scale()>2 || form.getAmount().compareTo(new BigDecimal("999999999.99"))>0 ||
            form.getDescription()==null || form.getDescription().isBlank() || form.getDescription().strip().length()>150 ||
            form.getOccurredOn()==null || form.getOccurredOn().isAfter(java.time.LocalDate.now()))
            throw new IllegalArgumentException("Enter a valid type, positive amount, description and date.");
        Club club=clubs.getClub(clubId);
        records.save(new GroupFinance(club,actor,form.getEntryType(),form.getAmount(),
            form.getDescription().strip(),form.getOccurredOn()));
    }
    private void requireManager(Student actor, Long clubId) {
        if (!clubs.canManageClub(actor,clubId)) throw new AccessDeniedException("Only club managers can view finances.");
    }
}
