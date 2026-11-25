package com.example.demo;

import com.example.demo.form.AnnouncementForm;
import com.example.demo.form.RegistrationForm;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CommunityRolesTests {
    @Autowired StudentService studentService;
    @Autowired StudentRepository students;
    @Autowired ClubService clubs;
    @Autowired AnnouncementService posts;
    @Autowired CommunityModerationService moderation;
    @Autowired SiteAdminService siteAdmin;
    @Autowired AnnouncementRepository announcements;
    @Autowired ModerationActionRepository audit;

    @Test void clubRosterIsVisibleOnlyToMembersAndSiteAdmins() {
        Club club = clubs.getClubs().get(0);
        Student member = student("Casey", "Alpha", "casey@csusm.edu", "81111111");
        Student outsider = student("Drew", "Beta", "drew@csusm.edu", "81111112");
        clubs.addMembership(club, member);
        assertEquals(1, clubs.getMembersForViewer(club.getClubId(), member).size());
        assertTrue(clubs.getMembersForViewer(club.getClubId(), outsider).isEmpty());
        assertTrue(clubs.getMembersForViewer(club.getClubId(), null).isEmpty());
        outsider.setSiteRole(SiteRole.SITE_ADMIN);
        students.saveAndFlush(outsider);
        assertEquals(1, clubs.getMembersForViewer(club.getClubId(), outsider).size());
    }

    @Test void onlyLeadersOrSiteAdminsCanChangeClubRolesAndLeadershipTransfers() {
        Club club = clubs.getClubs().get(0);
        Student leader = student("Ari", "Leader", "ari@csusm.edu", "82222221");
        Student member = student("Blake", "Member", "blake@csusm.edu", "82222222");
        Student admin = student("Site", "Admin", "admin@csusm.edu", "82222223");
        clubs.addMembership(club, leader);
        clubs.addMembership(club, member);
        admin.setSiteRole(SiteRole.SITE_ADMIN);
        students.saveAndFlush(admin);
        assertThrows(AccessDeniedException.class, () ->
            clubs.changeClubRole(member, club.getClubId(), leader.getUserId(), ClubRole.ADMIN));
        clubs.changeClubRole(admin, club.getClubId(), leader.getUserId(), ClubRole.LEADER);
        clubs.changeClubRole(leader, club.getClubId(), member.getUserId(), ClubRole.ADMIN);
        assertEquals(ClubRole.ADMIN, clubs.getRole(member, club.getClubId()));
        clubs.changeClubRole(leader, club.getClubId(), member.getUserId(), ClubRole.LEADER);
        assertEquals(ClubRole.LEADER, clubs.getRole(member, club.getClubId()));
        assertEquals(ClubRole.ADMIN, clubs.getRole(leader, club.getClubId()));
        assertThrows(IllegalArgumentException.class, () -> clubs.removeMembership(club, member));
    }

    @Test void onlyAuthorizedPeopleCanRemovePostsAndModerationIsAudited() {
        Club club = clubs.getClubs().get(0);
        Student author = student("Morgan", "Author", "author@csusm.edu", "83333331");
        Student moderator = student("Mina", "Moderator", "moderator@csusm.edu", "83333332");
        Student outsider = student("Sam", "Outsider", "outsider@csusm.edu", "83333333");
        Student site = student("Riley", "Site", "site@csusm.edu", "83333334");
        clubs.addMembership(club, author);
        clubs.addMembership(club, moderator);
        site.setSiteRole(SiteRole.SITE_ADMIN);
        students.saveAndFlush(site);
        clubs.changeClubRole(site, club.getClubId(), moderator.getUserId(), ClubRole.ADMIN);

        AnnouncementForm form = form("Club members message", club.getClubId(), Visibility.MEMBERS);
        Announcement post = posts.create(form, author);
        assertTrue(posts.getClubPosts(club.getClubId(), author).stream()
            .anyMatch(a -> a.getAnnouncementId().equals(post.getAnnouncementId())));
        assertTrue(posts.getClubPosts(club.getClubId(), outsider).isEmpty());
        assertTrue(posts.getFeed(site, null).stream().anyMatch(a -> a.getAnnouncementId().equals(post.getAnnouncementId())));
        assertThrows(AccessDeniedException.class, () -> moderation.removePost(outsider, post.getAnnouncementId(), "No"));
        assertThrows(IllegalArgumentException.class, () -> moderation.removePost(moderator, post.getAnnouncementId(), ""));
        moderation.removePost(moderator, post.getAnnouncementId(), "Violates the posted community guidelines");
        assertTrue(announcements.findById(post.getAnnouncementId()).isEmpty());
        assertTrue(audit.findAllByOrderByOccurredAtDesc().stream()
            .anyMatch(a -> a.getActionType().equals("POST_REMOVED")
                && a.getAnnouncementId().equals(post.getAnnouncementId())));
    }

    @Test void siteAdminCanChangeRolesButCannotRemoveTheLastSiteAdmin() {
        Student first = student("First", "Admin", "first@csusm.edu", "84444441");
        Student second = student("Second", "Student", "second@csusm.edu", "84444442");
        first.setSiteRole(SiteRole.SITE_ADMIN);
        students.saveAndFlush(first);
        assertThrows(AccessDeniedException.class, () -> siteAdmin.changeSiteRole(second, first.getUserId(), SiteRole.STUDENT));
        assertThrows(IllegalArgumentException.class, () -> siteAdmin.changeSiteRole(first, first.getUserId(), SiteRole.STUDENT));
        siteAdmin.changeSiteRole(first, second.getUserId(), SiteRole.SITE_ADMIN);
        siteAdmin.changeSiteRole(first, second.getUserId(), SiteRole.STUDENT);
        assertEquals(SiteRole.STUDENT, students.findById(second.getUserId()).orElseThrow().getSiteRole());
    }

    @Test void anySignedInStudentCanPublishPublicPosts() {
        Student student = student("Public", "Poster", "public@csusm.edu", "85555551");
        AnnouncementForm form = form("Public hello", null, Visibility.PUBLIC);
        Announcement created = posts.create(form, student);
        assertTrue(posts.getFeed(null, null).stream()
            .anyMatch(a -> a.getAnnouncementId().equals(created.getAnnouncementId())));
    }

    private Student student(String firstName, String lastName, String email, String id) {
        RegistrationForm form = new RegistrationForm();
        form.setFirstName(firstName); form.setLastName(lastName);
        form.setEmail(email); form.setStudentId(id);
        form.setPassword("local-test-password");
        return studentService.register(form);
    }
    private AnnouncementForm form(String title, Long clubId, Visibility visibility) {
        AnnouncementForm form = new AnnouncementForm();
        form.setTitle(title);
        form.setMessage("A sample test post with sufficient descriptive content.");
        form.setClubId(clubId);
        form.setVisibility(visibility);
        return form;
    }
}
