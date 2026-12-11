package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
/**
 * Represents a persisted event with a title, description, location, start and
 * end times, visibility, optional club association, and student creator.
 */
@Entity
@Table(name = "activities")
public class Activity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long activityId;
    @Column(nullable = false, length = 140)
    private String title;
    @Column(nullable = false, length = 2500)
    private String description;
    @Column(nullable = false, length = 150)
    private String location;
    @Column(nullable = false)
    private LocalDateTime startTime;
    @Column(nullable = false)
    private LocalDateTime endTime;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Visibility visibility;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "club_id")
    private Club club;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "creator_user_id", nullable = false)
    private Student creator;

    protected Activity() { }
    public Activity(String title, String description, String location, LocalDateTime startTime,
                    LocalDateTime endTime, Visibility visibility, Club club, Student creator) {
        this.title = title; this.description = description; this.location = location;
        this.startTime = startTime; this.endTime = endTime;
        this.visibility = visibility; this.club = club; this.creator = creator;
    }
    public Long getActivityId() { return activityId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public Visibility getVisibility() { return visibility; }
    public Club getClub() { return club; }
    public Student getCreator() { return creator; }
    public boolean isUpcoming() { return endTime != null && endTime.isAfter(LocalDateTime.now()); }
}
