package com.example.demo.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a student report about an announcement, including its reason,
 * review status, and reviewer information. Stores the announcement identifier
 * so reports can remain after the underlying post is removed.
 */
@Entity
@Table(name="post_reports", uniqueConstraints=@UniqueConstraint(columnNames={"reporter_user_id","announcement_id"}))
public class PostReport {
    /**
     * Defines whether an announcement report is open, dismissed, or resolved.
     */
    public enum Status { OPEN, DISMISSED, RESOLVED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long reportId;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="reporter_user_id",nullable=false) private Student reporter;
    @Column(name="announcement_id",nullable=false) private Long announcementId;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="club_id") private Club club;
    @Column(nullable=false,length=300) private String reason;
    @Column(nullable=false) private LocalDateTime createdAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status = Status.OPEN;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="reviewer_user_id") private Student reviewer;
    private LocalDateTime reviewedAt;
    protected PostReport(){}
    public PostReport(Student reporter, Announcement post, String reason){
        this.reporter=reporter;this.announcementId=post.getAnnouncementId();this.club=post.getClub();
        this.reason=reason;this.createdAt=LocalDateTime.now();
    }
    public Long getReportId(){return reportId;}
    public Student getReporter(){return reporter;}
    public Long getAnnouncementId(){return announcementId;}
    public Club getClub(){return club;}
    public String getReason(){return reason;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public Status getStatus(){return status;}
    public Student getReviewer(){return reviewer;}
    public LocalDateTime getReviewedAt(){return reviewedAt;}
    public void review(Student actor,Status newStatus) { this.reviewer=actor;this.status=newStatus;this.reviewedAt=LocalDateTime.now(); }
}
