package com.example.demo;

import com.example.demo.form.*;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Verifies club-scoped management and financial ledgers, event creation and
 * visibility, member management privileges, and public versus private club
 * posts.
 */
@SpringBootTest
@Transactional
class ClubManagerFeatureTests {
    @Autowired ClubService clubs;
    @Autowired FinanceService finances;
    @Autowired EventService events;
    @Autowired AnnouncementService posts;
    @Autowired StudentService students;
    @Autowired StudentRepository studentsRepository;

    @Test void managerTabAndFinanceLedgerAreClubScoped() {
        Club first = clubs.getClubs().get(0);
        Club second = clubs.getClubs().get(1);
        Student manager = student("Manager", "Example", "finmanager@csusm.edu", "927110010");
        Student member = student("Member", "Example", "finmember@csusm.edu", "927110020");
        Student site = student("Site", "Admin", "finsite@csusm.edu", "927110030");
        clubs.addMembership(first,manager);
        clubs.addMembership(first,member);
        site.setSiteRole(SiteRole.SITE_ADMIN); studentsRepository.saveAndFlush(site);
        assertFalse(clubs.canManageClub(member,first.getClubId()));
        assertThrows(AccessDeniedException.class, () -> finances.ledger(member,first.getClubId()));
        clubs.changeClubRole(site,first.getClubId(),manager.getUserId(),ClubRole.ADMIN);
        assertEquals(1,clubs.getManagedClubs(manager).size());
        assertThrows(AccessDeniedException.class, () -> finances.ledger(manager,second.getClubId()));
        assertThrows(AccessDeniedException.class, () -> finances.ledger(site,first.getClubId()));

        FinanceEntryForm income = entry(GroupFinance.EntryType.INCOME,"120.00","Fundraiser");
        FinanceEntryForm expense = entry(GroupFinance.EntryType.EXPENSE,"45.25","Materials");
        finances.addEntry(manager,first.getClubId(),income);
        finances.addEntry(manager,first.getClubId(),expense);
        assertEquals(0,new BigDecimal("74.75").compareTo(finances.balance(manager,first.getClubId())));
        assertEquals(2,finances.ledger(manager,first.getClubId()).size());
    }

    @Test void onlyMembersCanCreateClubEventsButEveryoneCanViewThem() {
        Club club = clubs.getClubs().get(0);
        Student member=student("Event", "Member", "eventmember@csusm.edu", "927110040");
        Student outsider=student("Event", "Visitor", "eventvisitor@csusm.edu", "927110050");
        ActivityForm form=new ActivityForm();
        form.setTitle("Community club workshop");
        form.setDescription("A hands-on club workshop open to campus visitors.");
        form.setLocation("Student Union");
        form.setStartTime(LocalDateTime.now().plusDays(7));
        form.setEndTime(LocalDateTime.now().plusDays(7).plusHours(2));
        form.setClubId(club.getClubId());
        form.setVisibility(Visibility.MEMBERS);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->events.saveActivity(form,outsider));
        clubs.addMembership(club,member);
        Activity created=events.saveActivity(form,member);
        assertEquals(Visibility.PUBLIC,created.getVisibility());
        assertNotNull(events.requireVisible(created.getActivityId(),outsider));
        assertNotNull(events.requireVisible(created.getActivityId(),null));
    }

    @Test void leadersAndClubAdminsHaveDistinctMemberManagementPrivileges() {
        Club club = clubs.getClubs().get(0);
        Student leader=student("Lead","Example","clublead@csusm.edu","927110060");
        Student admin=student("Admin","Example","clubadmin@csusm.edu","927110070");
        Student member=student("Student","Example","clubmember@csusm.edu","927110080");
        Student site=student("Site","Example","clubsite@csusm.edu","927110090");
        site.setSiteRole(SiteRole.SITE_ADMIN); studentsRepository.saveAndFlush(site);
        for (Student s:java.util.List.of(leader,admin,member)) clubs.addMembership(club,s);
        clubs.changeClubRole(site,club.getClubId(),leader.getUserId(),ClubRole.LEADER);
        clubs.changeClubRole(leader,club.getClubId(),admin.getUserId(),ClubRole.ADMIN);
        assertThrows(AccessDeniedException.class,()->clubs.changeClubRole(admin,club.getClubId(),member.getUserId(),ClubRole.ADMIN));
        assertThrows(AccessDeniedException.class,()->clubs.removeMember(member,club.getClubId(),admin.getUserId()));
        assertThrows(IllegalArgumentException.class,()->clubs.removeMember(admin,club.getClubId(),leader.getUserId()));
        clubs.removeMember(admin,club.getClubId(),member.getUserId());
        assertFalse(clubs.isMember(member,club.getClubId()));
        clubs.removeMember(leader,club.getClubId(),admin.getUserId());
        assertFalse(clubs.isMember(admin,club.getClubId()));
        assertThrows(IllegalArgumentException.class,()->clubs.removeMember(site,club.getClubId(),leader.getUserId()));
    }

    @Test void clubPublicPostsAppearForVisitorsAndPrivatePostsDoNot() {
        Club club = clubs.getClubs().get(0);
        Student author=student("Post","Author","postauthor@csusm.edu","927110100");
        clubs.addMembership(club,author);
        Student site=student("Site","Public","publicmoderator@csusm.edu","927119990");
        site.setSiteRole(SiteRole.SITE_ADMIN);studentsRepository.saveAndFlush(site);
        clubs.changeClubRole(site,club.getClubId(),author.getUserId(),ClubRole.LEADER);
        AnnouncementForm form=new AnnouncementForm();
        form.setTitle("Coding workshop");
        form.setMessage("Learn new tools at our club's public campus workshop.");
        form.setClubId(club.getClubId());
        form.setVisibility(Visibility.PUBLIC);
        var created=posts.create(form,author);
        assertTrue(posts.getFeed(null,null).stream().anyMatch(a -> a.getAnnouncementId().equals(created.getAnnouncementId())));
        form.setVisibility(Visibility.MEMBERS);form.setTitle("Member planning");
        var privatePost=posts.create(form,author);
        assertFalse(posts.getFeed(null,null).stream().anyMatch(a -> a.getAnnouncementId().equals(privatePost.getAnnouncementId())));
    }
    private FinanceEntryForm entry(GroupFinance.EntryType type,String amount,String reason){
        FinanceEntryForm f=new FinanceEntryForm();f.setEntryType(type);f.setAmount(new BigDecimal(amount));
        f.setDescription(reason);f.setOccurredOn(LocalDate.now());return f;
    }
    private Student student(String first,String last,String email,String id){
        RegistrationForm form=new RegistrationForm();form.setFirstName(first);form.setLastName(last);
        form.setEmail(email);form.setStudentId(id);form.setPassword("Temporary-demo-password1");form.setConfirmPassword("Temporary-demo-password1");
        return students.register(form);
    }
}
