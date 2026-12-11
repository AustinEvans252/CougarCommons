package com.example.demo.service;

import com.example.demo.form.*;
import com.example.demo.model.*;
import org.springframework.stereotype.Service;

/**
 * Coordinates club join and leave workflows and event and announcement
 * publishing by resolving student accounts and delegating to specialized
 * services.
 */
@Service
public class ClubManagementFacade {
    private final ClubService clubs;
    private final StudentService students;
    private final EventService events;
    private final AnnouncementService posts;
    public ClubManagementFacade(ClubService clubs, StudentService students, EventService events, AnnouncementService posts) {
        this.clubs=clubs; this.students=students; this.events=events; this.posts=posts;
    }
    public void joinClubWorkflow(Long userId, Long clubId) {
        clubs.addMembership(clubs.getClub(clubId), students.require(userId));
    }
    public void leaveClubWorkflow(Long userId, Long clubId) {
        clubs.removeMembership(clubs.getClub(clubId), students.require(userId));
    }
    public Activity publishEventWorkflow(Long userId, ActivityForm form) {
        return events.saveActivity(form, students.require(userId));
    }
    public Announcement publishAnnouncementWorkflow(Long userId, AnnouncementForm form) {
        return posts.create(form,students.require(userId));
    }
}
