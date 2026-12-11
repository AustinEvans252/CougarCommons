package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.service.*;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
/**
 * Handles the club directory and individual club pages, including event
 * calendars, announcements, membership changes, roster access, and authorized
 * member role changes or removal.
 */
@Controller
@RequestMapping("/clubs")
public class ClubController {
    private final ClubService clubs;
    private final ClubManagementFacade facade;
    private final CurrentStudent current;
    private final EventService events;
    private final AnnouncementService posts;
    private final CommunityModerationService moderation;
    private final CalendarGridBuilder calendarGrids;
    public ClubController(ClubService clubs, ClubManagementFacade facade, CurrentStudent current,
                          EventService events, AnnouncementService posts, CommunityModerationService moderation,
                          CalendarGridBuilder calendarGrids) {
        this.clubs=clubs; this.facade=facade; this.current=current; this.events=events;
        this.posts=posts; this.moderation=moderation;this.calendarGrids=calendarGrids;
    }
    @GetMapping
    public String viewClubs(@RequestParam(required=false) String q, Model model) {
        String query = q==null?"":q.strip().toLowerCase(Locale.ROOT);
        Student student = current.get();
        model.addAttribute("activePage","clubs");
        model.addAttribute("q",q==null?"":q);
        model.addAttribute("clubs", clubs.getClubs().stream().filter(c -> query.isEmpty()
            || c.getName().toLowerCase(Locale.ROOT).contains(query)
            || c.getCategory().toLowerCase(Locale.ROOT).contains(query)).toList());
        model.addAttribute("joinedClubIds", clubs.getEnrolledClubs(student).stream().map(Club::getClubId).toList());
        return "clubs";
    }
    @GetMapping("/{clubId}")
    public String club(@PathVariable Long clubId,@RequestParam(required=false) String month,Model model) {
        Club club = clubs.getClub(clubId);
        Student student = current.get();
        boolean member = clubs.isMember(student, clubId);
        model.addAttribute("activePage","clubs");
        model.addAttribute("club",club);
        model.addAttribute("isMember",member);
        model.addAttribute("clubRole",clubs.getRole(student,clubId));
        model.addAttribute("canSeeRoster",clubs.canSeeRoster(student,clubId));
        model.addAttribute("canManageRoles",clubs.canManageRoles(student,clubId));
        model.addAttribute("canModerateClub",clubs.canModerate(student,clubId));
        model.addAttribute("members",clubs.getMembersForViewer(clubId,student));
        model.addAttribute("memberCount",clubs.countMembers(clubId));
        model.addAttribute("events",events.getClubActivities(clubId,student));
        model.addAttribute("clubCalendar", calendarGrids.build(month,events.getClubActivities(clubId,student),java.util.List.of()));
        model.addAttribute("posts",posts.getClubPosts(clubId,student));
        model.addAttribute("moderation",moderation);
        return "club-detail";
    }
    @PostMapping("/{clubId}/join")
    public String joinClub(@PathVariable Long clubId) {
        facade.joinClubWorkflow(current.require().getUserId(),clubId);
        return "redirect:/clubs/"+clubId+"?joined";
    }
    @PostMapping("/{clubId}/leave")
    public String leaveClub(@PathVariable Long clubId) {
        try {
            facade.leaveClubWorkflow(current.require().getUserId(),clubId);
            return "redirect:/clubs/"+clubId+"?left";
        } catch (IllegalArgumentException ex) {
            return "redirect:/clubs/"+clubId+"?transferFirst";
        }
    }
    @PostMapping("/{clubId}/members/{userId}/role")
    public String assignClubRole(@PathVariable Long clubId, @PathVariable Long userId,
                                 @RequestParam ClubRole role,
                                 @RequestParam(required=false) String returnTo) {
        try {
            clubs.changeClubRole(current.require(),clubId,userId,role);
            return "redirect:/clubs/"+clubId+("manager".equals(returnTo) ? "/manage?roleUpdated" : "?roleUpdated");
        } catch (IllegalArgumentException ex) {
            return "redirect:/clubs/"+clubId+("manager".equals(returnTo) ? "/manage?roleError" : "?roleError");
        }
    }
    @PostMapping("/{clubId}/members/{userId}/remove")
    public String removeMember(@PathVariable Long clubId, @PathVariable Long userId) {
        try {
            clubs.removeMember(current.require(),clubId,userId);
            return "redirect:/clubs/"+clubId+"/manage?memberRemoved";
        } catch (IllegalArgumentException ex) {
            return "redirect:/clubs/"+clubId+"/manage?memberError";
        }
    }
}
