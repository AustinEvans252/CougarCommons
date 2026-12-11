package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
/**
 * Represents a persisted announcement with a title, message, publication
 * timestamp, visibility, optional club association, and student author.
 */
@Entity
@Table(name = "announcements")
public class Announcement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long announcementId;
    @Column(nullable = false, length = 150)
    private String title;
    @Column(nullable = false, length = 4000)
    private String message;
    @Column(nullable = false)
    private LocalDateTime publishDate;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Visibility visibility;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "club_id")
    private Club club;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "author_user_id", nullable = false)
    private Student author;

    protected Announcement() { }
    public Announcement(String title, String message, Visibility visibility, Club club, Student author) {
        this.title = title; this.message = message; this.visibility = visibility;
        this.club = club; this.author = author; this.publishDate = LocalDateTime.now();
    }
    public Long getAnnouncementId() { return announcementId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public LocalDateTime getPublishDate() { return publishDate; }
    public Visibility getVisibility() { return visibility; }
    public Club getClub() { return club; }
    public Student getAuthor() { return author; }
    public boolean isRecent() { return publishDate.isAfter(LocalDateTime.now().minusDays(7)); }
}
