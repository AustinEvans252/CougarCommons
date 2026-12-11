package com.example.demo.service;
import com.example.demo.model.*;
import org.springframework.stereotype.Service;
/**
 * Evaluates publishing permissions and content visibility based on student
 * authentication, club membership, site administrator privileges, and public
 * or members-only access rules.
 */
@Service
public class PermissionService {
    private final ClubService clubs;
    public PermissionService(ClubService clubs) { this.clubs = clubs; }
    public boolean checkPermission(Student student, String action, Club club) {
        if (student == null) return false;
        if (!action.equals("PUBLISH_POST") && !action.equals("PUBLISH_EVENT")) return false;
        // Global posts and all public posts are reserved for leaders and site admins.
        // Independent events remain open to signed-in students.
        if (club == null) return !action.equals("PUBLISH_POST") || student.isSiteAdmin() || clubs.isLeaderOfAnyClub(student);
        // Site moderators also join clubs before publishing on their behalf.
        return clubs.isMember(student, club.getClubId());
    }
    public boolean canView(Visibility visibility, Club club, Student student) {
        return visibility == Visibility.PUBLIC || (student != null && (student.isSiteAdmin()
            || (club != null && clubs.isMember(student, club.getClubId()))));
    }
    public boolean canViewActivity(Activity activity, Student student) {
        // Club calendars are publicly discoverable, even for legacy MEMBERS records.
        return activity.getClub() != null || canView(activity.getVisibility(), activity.getClub(), student);
    }
    public boolean canViewAnnouncement(Announcement post, Student student) {
        return canView(post.getVisibility(), post.getClub(), student);
    }
}
