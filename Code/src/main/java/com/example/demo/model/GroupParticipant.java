package com.example.demo.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
/**
 * Represents a persisted membership connecting a student to a club, with a
 * join timestamp and the student's club-specific role.
 */
@Entity
@Table(name = "group_participants", uniqueConstraints = @UniqueConstraint(columnNames = {"student_user_id", "club_id"}))
public class GroupParticipant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long membershipId;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_user_id", nullable = false)
    private Student student;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;
    @Column(nullable = false)
    private LocalDateTime joinedAt;
    // Existing membership rows have NULL here; treat them as MEMBER.
    @Enumerated(EnumType.STRING)
    @Column(name = "club_role", length = 24)
    private ClubRole clubRole = ClubRole.MEMBER;

    protected GroupParticipant() { }
    public GroupParticipant(Student student, Club club) {
        this.student = student;
        this.club = club;
        this.joinedAt = LocalDateTime.now();
    }
    public Long getMembershipId() { return membershipId; }
    public Student getStudent() { return student; }
    public Club getClub() { return club; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public ClubRole getClubRole() { return clubRole == null ? ClubRole.MEMBER : clubRole; }
    public void setClubRole(ClubRole clubRole) { this.clubRole = clubRole; }
    public boolean isLeader() { return getClubRole() == ClubRole.LEADER; }
    public boolean isClubAdmin() { return getClubRole() == ClubRole.ADMIN || isLeader(); }
}
