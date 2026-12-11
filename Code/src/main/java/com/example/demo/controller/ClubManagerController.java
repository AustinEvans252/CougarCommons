package com.example.demo.controller;

import com.example.demo.form.FinanceEntryForm;
import com.example.demo.model.*;
import com.example.demo.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
/**
 * Handles club management pages and financial ledger submissions, assembling
 * club-specific management information and enforcing manager access.
 */
@Controller
public class ClubManagerController {
    private final ClubService clubs;
    private final CurrentStudent current;
    private final FinanceService finance;
    private final AnnouncementService posts;
    private final CommunityModerationService moderation;
    private final ReportService reports;
    public ClubManagerController(ClubService clubs, CurrentStudent current, FinanceService finance,
                                 AnnouncementService posts, CommunityModerationService moderation,ReportService reports) {
        this.clubs=clubs; this.current=current; this.finance=finance;
        this.posts=posts; this.moderation=moderation;this.reports=reports;
    }
    @GetMapping("/manage/clubs")
    public String myManagedClubs(Model model) {
        model.addAttribute("activePage","manager");
        model.addAttribute("managedClubs", clubs.getManagedClubs(current.require()));
        return "managed-clubs";
    }
    @GetMapping("/clubs/{clubId}/manage")
    public String manage(@PathVariable Long clubId, Model model) {
        Student actor=current.require();
        requireManager(actor,clubId);
        if (!model.containsAttribute("financeEntryForm")) model.addAttribute("financeEntryForm",new FinanceEntryForm());
        model.addAttribute("activePage","manager");
        model.addAttribute("club",clubs.getClub(clubId));
        model.addAttribute("role",clubs.getRole(actor,clubId));
        model.addAttribute("canAssignRoles",clubs.canManageRoles(actor,clubId));
        model.addAttribute("members",clubs.getMembersForViewer(clubId,actor));
        model.addAttribute("posts",posts.getClubPosts(clubId,actor));
        model.addAttribute("openReports",reports.openClubReports(actor,clubId));
        model.addAttribute("moderation",moderation);
        model.addAttribute("ledger",finance.ledger(actor,clubId));
        model.addAttribute("balance",finance.balance(actor,clubId));
        return "club-manager";
    }
    @PostMapping("/clubs/{clubId}/manage/finances")
    public String recordFinance(@PathVariable Long clubId,
                                @Valid @ModelAttribute("financeEntryForm") FinanceEntryForm form,
                                BindingResult errors, Model model) {
        Student actor=current.require();
        requireManager(actor,clubId);
        if (errors.hasErrors()) {
            manage(clubId,model);
            return "club-manager";
        }
        try { finance.addEntry(actor,clubId,form); }
        catch (IllegalArgumentException ex) {
            errors.reject("finance",ex.getMessage());
            manage(clubId,model);
            return "club-manager";
        }
        return "redirect:/clubs/"+clubId+"/manage?financeSaved";
    }
    private void requireManager(Student actor, Long clubId) {
        if (!clubs.canManageClub(actor,clubId)) throw new AccessDeniedException("Only club leaders and club admins can access this page.");
    }
}
