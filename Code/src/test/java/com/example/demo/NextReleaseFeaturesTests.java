package com.example.demo;

import com.example.demo.form.*;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.*;
import jakarta.validation.Validator;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Verifies registration validation, public posting and deletion permissions,
 * report and moderation auditing, and personal calendar privacy and
 * suggestions.
 */
@SpringBootTest
@Transactional
class NextReleaseFeaturesTests {
    @Autowired StudentService studentService;
    @Autowired StudentRepository studentRepository;
    @Autowired ClubService clubs;
    @Autowired AnnouncementService posts;
    @Autowired CommunityModerationService moderation;
    @Autowired ReportService reports;
    @Autowired PersonalCalendarService calendar;
    @Autowired EventService events;
    @Autowired PostReportRepository reportRepository;
    @Autowired EventEnrollmentRepository enrollments;
    @Autowired Validator validator;

    private Student student(String username, String id) {
        RegistrationForm form = new RegistrationForm();
        form.setFirstName("Demo");form.setLastName(username);
        form.setEmail(username + "@cougars.csusm.edu");form.setStudentId(id);
        form.setPassword("SecurePassword123");form.setConfirmPassword("SecurePassword123");
        return studentService.register(form);
    }
    private AnnouncementForm post(Club club, Visibility visibility) {
        AnnouncementForm f = new AnnouncementForm();
        f.setTitle("Test announcement");f.setMessage("This is a test announcement with some useful content.");
        f.setVisibility(visibility);f.setClubId(club==null?null:club.getClubId());return f;
    }
    private ActivityForm activity(Club club) {
        ActivityForm f=new ActivityForm();f.setTitle("Test club meetup");
        f.setDescription("An event for our test student members to try out.");
        f.setLocation("Campus common room");f.setStartTime(LocalDateTime.now().plusDays(3));
        f.setEndTime(LocalDateTime.now().plusDays(3).plusHours(1));
        f.setClubId(club.getClubId());return f;
    }

    @Test void strictRegistrationValidationAndConfirmation() {
        RegistrationForm f = new RegistrationForm();
        f.setFirstName("Demo");f.setLastName("Test");f.setEmail("demo@csusm.edu");
        f.setStudentId("12345A789");f.setPassword("password1");f.setConfirmPassword("other");
        assertFalse(validator.validate(f).isEmpty());
        assertThrows(IllegalArgumentException.class,()->studentService.register(f));
        f.setStudentId("123456789");f.setPassword("SecurePassword123");
        f.setConfirmPassword("badPassword123");
        assertFalse(validator.validate(f).isEmpty());
        assertThrows(IllegalArgumentException.class,()->studentService.register(f));
        f.setConfirmPassword("SecurePassword123");
        assertTrue(validator.validate(f).isEmpty());
        assertNotNull(studentService.register(f).getUserId());
    }

    @Test void publicPostingOnlyClubLeaderAndSiteAdminAndNoAuthorDelete() {
        Club club=clubs.getClubs().get(0);
        Student member=student("policyMember", "940000001");
        Student admin=student("policyAdmin", "940000002");
        Student site=student("policySite", "940000003");
        site.setSiteRole(SiteRole.SITE_ADMIN);studentRepository.saveAndFlush(site);
        clubs.addMembership(club,member);clubs.addMembership(club,admin);
        clubs.changeClubRole(site,club.getClubId(),admin.getUserId(),ClubRole.ADMIN);
        assertThrows(AccessDeniedException.class,()->posts.create(post(club,Visibility.PUBLIC),member));
        assertThrows(AccessDeniedException.class,()->posts.create(post(club,Visibility.PUBLIC),admin));
        assertThrows(AccessDeniedException.class,()->posts.create(post(null,Visibility.PUBLIC),member));
        var membersOnly=posts.create(post(club,Visibility.MEMBERS),member);
        assertFalse(moderation.canRemove(member,membersOnly));
        assertThrows(AccessDeniedException.class,()->moderation.removePost(member,membersOnly.getAnnouncementId(),"Wrong"));
        assertTrue(moderation.canRemove(admin,membersOnly));
        clubs.changeClubRole(site,club.getClubId(),member.getUserId(),ClubRole.LEADER);
        assertNotNull(posts.create(post(club,Visibility.PUBLIC),member).getAnnouncementId());
        assertNotNull(posts.create(post(null,Visibility.PUBLIC),site).getAnnouncementId());
    }

    @Test void reportingAndRemovalKeepAnAuditRecord() {
        Club club=clubs.getClubs().get(0);
        Student member=student("reportMember", "940000004");
        Student reporter=student("reportViewer", "940000005");
        Student moderator=student("reportMod", "940000006");
        Student site=student("reportSite", "940000007");
        site.setSiteRole(SiteRole.SITE_ADMIN);studentRepository.saveAndFlush(site);
        clubs.addMembership(club,member);clubs.addMembership(club,moderator);
        clubs.changeClubRole(site,club.getClubId(),moderator.getUserId(),ClubRole.ADMIN);
        var restricted=posts.create(post(club,Visibility.MEMBERS),member);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                ()->reports.report(reporter,restricted.getAnnouncementId(),"Looks inappropriate"));
        clubs.addMembership(club,reporter);
        reports.report(reporter,restricted.getAnnouncementId(),"Looks inappropriate");
        assertThrows(IllegalArgumentException.class,
                ()->reports.report(reporter,restricted.getAnnouncementId(),"Looks inappropriate"));
        assertEquals(1,reports.openClubReports(moderator,club.getClubId()).size());
        Long id=restricted.getAnnouncementId();
        moderation.removePost(moderator,id,"Post violated our community standards");
        assertTrue(reports.openClubReports(moderator,club.getClubId()).isEmpty());
        assertEquals(PostReport.Status.RESOLVED,reportRepository.findAll().get(0).getStatus());
    }

    @Test void calendarsOfferOptionalClubEventsAndPrivateByDefault() {
        Club club=clubs.getClubs().get(0);
        Student creator=student("calendarCreator", "940000008");
        Student viewer=student("calendarViewer", "940000009");
        clubs.addMembership(club,creator);clubs.addMembership(club,viewer);
        Activity event=events.saveActivity(activity(club),creator);
        assertEquals(1,calendar.clubSuggestions(viewer).size());
        assertFalse(viewer.isCalendarPublic());
        calendar.add(viewer,event.getActivityId());
        calendar.add(viewer,event.getActivityId());
        assertTrue(calendar.isSaved(viewer,event.getActivityId()));
        assertEquals(1,calendar.saved(viewer).size());
        assertEquals(1,enrollments.findAllByStudent_UserId(viewer.getUserId()).size());
        assertTrue(calendar.clubSuggestions(viewer).isEmpty());
        studentService.setCalendarPublic(viewer,true);
        assertTrue(studentService.require(viewer.getUserId()).isCalendarPublic());
        calendar.remove(viewer,event.getActivityId());
        assertFalse(calendar.isSaved(viewer,event.getActivityId()));
    }
}
