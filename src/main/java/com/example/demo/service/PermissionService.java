package com.example.demo.service;
import com.example.demo.model.*;
import org.springframework.stereotype.Service;

@Service
public class PermissionService {
    private final ClubService clubs;
    public PermissionService(ClubService clubs) { this.clubs = clubs; }
    public boolean checkPermission(Student student, String action, Club club) {
        if (student == null) return false;
        if (!action.equals("PUBLISH_POST") && !action.equals("PUBLISH_EVENT")) return false;
        if (club == null) return true; // Any signed-in student can publish a campus-wide post/event.
        return student.isSiteAdmin() || clubs.isMember(student, club.getClubId());
    }
    public boolean canView(Visibility visibility, Club club, Student student) {
        return visibility == Visibility.PUBLIC || (student != null && (student.isSiteAdmin()
            || (club != null && clubs.isMember(student, club.getClubId()))));
    }
    public boolean canViewActivity(Activity activity, Student student) {
        return canView(activity.getVisibility(), activity.getClub(), student);
    }
    public boolean canViewAnnouncement(Announcement post, Student student) {
        return canView(post.getVisibility(), post.getClub(), student);
    }
}
