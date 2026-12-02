package com.example.demo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** One audited ledger entry for a single club; no payment processing is performed. */
@Entity
@Table(name = "group_finances")
public class GroupFinance {
    public enum EntryType { INCOME, EXPENSE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long financeId;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "entered_by_user_id", nullable = false)
    private Student enteredBy;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private EntryType entryType;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 150)
    private String description;
    @Column(nullable = false)
    private LocalDate occurredOn;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected GroupFinance() { }
    public GroupFinance(Club club, Student enteredBy, EntryType entryType, BigDecimal amount,
                        String description, LocalDate occurredOn) {
        this.club = club;
        this.enteredBy = enteredBy;
        this.entryType = entryType;
        this.amount = amount;
        this.description = description;
        this.occurredOn = occurredOn;
        this.createdAt = LocalDateTime.now();
    }
    public Long getFinanceId() { return financeId; }
    public Club getClub() { return club; }
    public Student getEnteredBy() { return enteredBy; }
    public EntryType getEntryType() { return entryType; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDate getOccurredOn() { return occurredOn; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
