package com.example.demo.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
/**
 * Represents a persisted audit record for a moderation or administrative
 * action, including the acting student, action type, relevant target
 * identifiers, details, and timestamp.
 */
@Entity
@Table(name = "moderation_actions")
public class ModerationAction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long actionId;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "actor_user_id", nullable = false)
    private Student actor;
    @Column(nullable = false, length = 50)
    private String actionType;
    private Long targetUserId;
    private Long clubId;
    private Long announcementId;
    @Column(nullable = false, length = 300)
    private String details;
    @Column(nullable = false)
    private LocalDateTime occurredAt;

    protected ModerationAction() { }
    public ModerationAction(Student actor, String actionType, Long targetUserId, Long clubId,
                            Long announcementId, String details) {
        this.actor = actor; this.actionType = actionType; this.targetUserId = targetUserId;
        this.clubId = clubId; this.announcementId = announcementId;
        this.details = details; this.occurredAt = LocalDateTime.now();
    }
    public Long getActionId() { return actionId; }
    public Student getActor() { return actor; }
    public String getActionType() { return actionType; }
    public Long getTargetUserId() { return targetUserId; }
    public Long getClubId() { return clubId; }
    public Long getAnnouncementId() { return announcementId; }
    public String getDetails() { return details; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
}
