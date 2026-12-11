package com.example.demo.service;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
/**
 * Manages events saved to student calendars, retrieves saved event
 * identifiers, adds or removes visible events, and suggests events from joined
 * clubs.
 */
@Service
public class PersonalCalendarService {
    private final EventEnrollmentRepository enrollments;
    private final EventService events;
    private final ClubService clubs;
    public PersonalCalendarService(EventEnrollmentRepository enrollments,EventService events,ClubService clubs){
        this.enrollments=enrollments;this.events=events;this.clubs=clubs;
    }
    @Transactional(readOnly=true)
    public List<Activity> saved(Student owner){
        if(owner==null)throw new AccessDeniedException("Sign in first.");
        return enrollments.findAllByStudent_UserId(owner.getUserId()).stream().map(EventEnrollment::getActivity)
            .sorted(Comparator.comparing(Activity::getStartTime)).toList();
    }
    @Transactional(readOnly=true)
    public Set<Long> savedIds(Student owner){
        if(owner==null)return Set.of();
        return enrollments.findAllByStudent_UserId(owner.getUserId()).stream()
            .map(e->e.getActivity().getActivityId()).collect(Collectors.toSet());
    }
    @Transactional(readOnly=true)
    public boolean isSaved(Student student,Long activityId){
        return student!=null && enrollments.existsByStudent_UserIdAndActivity_ActivityId(student.getUserId(),activityId);
    }
    @Transactional
    public void add(Student student,Long activityId){
        if(student==null)throw new AccessDeniedException("Sign in first.");
        Activity activity=events.requireVisible(activityId,student);
        if(!enrollments.existsByStudent_UserIdAndActivity_ActivityId(student.getUserId(),activityId))
            enrollments.save(new EventEnrollment(student,activity));
    }
    @Transactional
    public void remove(Student student,Long activityId){
        if(student==null)throw new AccessDeniedException("Sign in first.");
        enrollments.findByStudent_UserIdAndActivity_ActivityId(student.getUserId(),activityId)
            .ifPresent(enrollments::delete);
    }
    @Transactional(readOnly=true)
    public List<Activity> clubSuggestions(Student student){
        if(student==null)return List.of();
        Set<Long> joined=clubs.getEnrolledClubs(student).stream().map(Club::getClubId).collect(Collectors.toSet());
        Set<Long> booked=savedIds(student);
        return events.getActivitiesForUser(student).stream()
            .filter(a -> a.getClub()!=null && joined.contains(a.getClub().getClubId()) && !booked.contains(a.getActivityId()))
            .filter(Activity::isUpcoming).toList();
    }
}
