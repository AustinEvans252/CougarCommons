package com.example.demo;

import com.example.demo.form.ActivityForm;
import com.example.demo.form.AnnouncementForm;
import com.example.demo.form.RegistrationForm;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Checks that the Spring application context loads and verifies campus
 * registration constraints, membership-based post access, and event
 * visibility.
 */
@SpringBootTest
@Transactional
class DemoApplicationTests {
    @Autowired StudentService students;
    @Autowired ClubService clubs;
    @Autowired EventService events;
    @Autowired AnnouncementService posts;
    @Autowired ClubManagementFacade facade;
    @Autowired StudentRepository studentRepository;

    @Test void contextLoads() {
        assertFalse(clubs.getClubs().isEmpty());
    }

    @Test void requiresCampusEmailAndUniqueStudentId() {
        RegistrationForm invalid = form("Bad", "Email", "bad@example.org", "123456789");
        assertThrows(IllegalArgumentException.class, () -> students.register(invalid));
        RegistrationForm valid = form("Morgan", "Test", "morgan@csusm.edu", "123456789");
        Student created = students.register(valid);
        assertNotNull(created.getUserId());
        assertNotEquals("local-test-password", created.getPasswordHash());
        assertThrows(IllegalArgumentException.class, () -> students.register(
            form("Second", "Person", "second@cougars.csusm.edu", "123456789")));
    }

    @Test void membershipProtectsPostsAndEventsArePubliclyVisible() {
        Student author = students.register(form("Taylor", "Member", "taylor@csusm.edu", "223456780"));
        Student outsider = students.register(form("Robin", "Visitor", "robin@cougars.csusm.edu", "323456780"));
        Club club = clubs.getClubs().get(0);
        assertFalse(clubs.isMember(author, club.getClubId()));

        AnnouncementForm postForm = new AnnouncementForm();
        postForm.setTitle("Members update");
        postForm.setMessage("This is private club information for members only.");
        postForm.setClubId(club.getClubId());
        postForm.setVisibility(Visibility.MEMBERS);
        assertThrows(ResponseStatusException.class, () -> facade.publishAnnouncementWorkflow(author.getUserId(), postForm));

        facade.joinClubWorkflow(author.getUserId(), club.getClubId());
        var post = facade.publishAnnouncementWorkflow(author.getUserId(), postForm);
        assertTrue(posts.getFeed(author, null).stream().anyMatch(p -> p.getAnnouncementId().equals(post.getAnnouncementId())));
        assertTrue(posts.getFeed(outsider, null).stream().noneMatch(p -> p.getAnnouncementId().equals(post.getAnnouncementId())));
        assertTrue(posts.getFeed(null, null).stream().noneMatch(p -> p.getAnnouncementId().equals(post.getAnnouncementId())));

        ActivityForm activityForm = new ActivityForm();
        activityForm.setTitle("Private members meetup");
        activityForm.setDescription("Our member-only planning session for the semester.");
        activityForm.setLocation("Campus meeting room");
        activityForm.setStartTime(LocalDateTime.now().plusDays(3));
        activityForm.setEndTime(LocalDateTime.now().plusDays(3).plusHours(1));
        activityForm.setClubId(club.getClubId());
        activityForm.setVisibility(Visibility.MEMBERS);
        Activity activity = facade.publishEventWorkflow(author.getUserId(), activityForm);
        assertNotNull(events.requireVisible(activity.getActivityId(), author));
        assertNotNull(events.requireVisible(activity.getActivityId(), outsider));
        assertNotNull(events.requireVisible(activity.getActivityId(), null));
        assertEquals(Visibility.PUBLIC, activity.getVisibility());
        assertTrue(events.getActivitiesForUser(outsider).stream().anyMatch(a -> a.getActivityId().equals(activity.getActivityId())));
    }

    private RegistrationForm form(String first, String last, String email, String id) {
        RegistrationForm form = new RegistrationForm();
        form.setFirstName(first);
        form.setLastName(last);
        form.setEmail(email);
        form.setStudentId(id);
        form.setPassword("Local-test-password1");form.setConfirmPassword("Local-test-password1");
        return form;
    }
}
