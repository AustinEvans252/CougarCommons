package com.example.demo.service;

import com.example.demo.form.AnnouncementForm;
import com.example.demo.model.*;
import com.example.demo.repository.AnnouncementRepository;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
/**
 * Manages announcement creation and retrieval, filters feeds by visibility and
 * search text, retrieves club and author posts, and enforces publishing rules.
 */
@Service
public class AnnouncementService {
    private final AnnouncementRepository announcements;
    private final ClubService clubs;
    private final PermissionService permissions;
    public AnnouncementService(AnnouncementRepository announcements, ClubService clubs, PermissionService permissions) {
        this.announcements=announcements; this.clubs=clubs; this.permissions=permissions;
    }
    @Transactional(readOnly=true)
    public List<Announcement> getFeed(Student student, String query) {
        String text=query==null?"":query.strip().toLowerCase(Locale.ROOT);
        return announcements.findAllByOrderByPublishDateDesc().stream()
            .filter(a->permissions.canViewAnnouncement(a,student))
            .filter(a->text.isEmpty() || a.getTitle().toLowerCase(Locale.ROOT).contains(text)
                || a.getMessage().toLowerCase(Locale.ROOT).contains(text)
                || (a.getClub()!=null && a.getClub().getName().toLowerCase(Locale.ROOT).contains(text)))
            .toList();
    }
    @Transactional(readOnly=true)
    public List<Announcement> getClubPosts(Long clubId, Student student) {
        return announcements.findAllByClub_ClubIdOrderByPublishDateDesc(clubId).stream()
               .filter(a->permissions.canViewAnnouncement(a,student)).toList();
    }
    @Transactional(readOnly=true)
    public List<Announcement> getMyPosts(Student student) {
        return announcements.findAllByAuthor_UserIdOrderByPublishDateDesc(student.getUserId());
    }
    @Transactional
    public Announcement create(AnnouncementForm form, Student student) {
        Club club = form.getClubId()==null?null:clubs.getClub(form.getClubId());
        if (form.getVisibility() == Visibility.PUBLIC && !student.isSiteAdmin() && !clubs.isLeaderOfAnyClub(student))
            throw new org.springframework.security.access.AccessDeniedException("Only club leaders and site administrators can publish public posts.");
        if (form.getVisibility()==Visibility.MEMBERS && club==null)
            throw new IllegalArgumentException("Members-only posts must belong to a club.");
        if (!permissions.checkPermission(student,"PUBLISH_POST",club))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Join the club before publishing there.");
        return announcements.save(new Announcement(form.getTitle().strip(),form.getMessage().strip(),
                    form.getVisibility(),club,student));
    }
}
