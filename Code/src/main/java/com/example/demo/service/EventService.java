package com.example.demo.service;

import com.example.demo.form.ActivityForm;
import com.example.demo.model.*;
import com.example.demo.repository.ActivityRepository;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
/**
 * Manages event creation, time and publishing validation, and visibility-
 * filtered retrieval of activities globally, by club, or by creator.
 */
@Service
public class EventService {
    private final ActivityRepository activities;
    private final ClubService clubs;
    private final PermissionService permissions;
    public EventService(ActivityRepository activities, ClubService clubs, PermissionService permissions) {
        this.activities=activities; this.clubs=clubs; this.permissions=permissions;
    }
    @Transactional(readOnly=true)
    public List<Activity> getActivitiesForUser(Student student) {
        return activities.findAllByOrderByStartTimeAsc().stream()
          .filter(a->permissions.canViewActivity(a,student)).toList();
    }
    @Transactional(readOnly=true)
    public List<Activity> getClubActivities(Long clubId, Student student) {
        return activities.findAllByClub_ClubIdOrderByStartTimeAsc(clubId).stream()
            .filter(a->permissions.canViewActivity(a,student)).toList();
    }
    @Transactional(readOnly=true)
    public List<Activity> getCreatedActivities(Student student) {
        return activities.findAllByCreator_UserIdOrderByStartTimeDesc(student.getUserId()).stream()
            .filter(a -> permissions.canViewActivity(a, student)).toList();
    }
    @Transactional(readOnly=true)
    public Activity requireVisible(Long activityId, Student student) {
        Activity activity = activities.findById(activityId)
             .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!permissions.canViewActivity(activity,student)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return activity;
    }
    @Transactional
    public Activity saveActivity(ActivityForm form, Student student) {
        if (form.getStartTime() == null || form.getEndTime() == null ||
            !form.getEndTime().isAfter(form.getStartTime()) || !form.getStartTime().isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Choose a future start time and an end time after it.");
        Club club = form.getClubId()==null ? null : clubs.getClub(form.getClubId());
        // All club events are visible to everyone. Only members can publish them.
        if (club == null && form.getVisibility()==Visibility.MEMBERS)
            throw new IllegalArgumentException("Campus-wide events must be public.");
        if (!permissions.checkPermission(student, "PUBLISH_EVENT", club))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join the club before publishing its events.");
        return activities.save(new Activity(form.getTitle().strip(),form.getDescription().strip(),
                form.getLocation().strip(), form.getStartTime(),form.getEndTime(),
                Visibility.PUBLIC,club,student));
    }
}
