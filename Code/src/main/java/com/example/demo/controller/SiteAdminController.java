package com.example.demo.controller;

import com.example.demo.model.SiteRole;
import com.example.demo.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
/**
 * Handles site administrator dashboard requests and site role updates,
 * displaying users, posts, reports, and moderation information through the
 * associated services.
 */
@Controller
@RequestMapping("/admin")
public class SiteAdminController {
    private final CurrentStudent current;
    private final SiteAdminService admin;
    private final ClubService clubs;
    private final ReportService reports;
    public SiteAdminController(CurrentStudent current, SiteAdminService admin, ClubService clubs,ReportService reports) {
        this.current = current; this.admin = admin; this.clubs = clubs;this.reports=reports;
    }
    @GetMapping
    public String overview(Model model) {
        var actor = current.require();
        model.addAttribute("openReports",reports.openSiteReports(actor));
        model.addAttribute("users", admin.users(actor));
        model.addAttribute("allPosts", admin.allPosts(actor));
        model.addAttribute("auditLog", admin.log(actor).stream().limit(35).toList());
        model.addAttribute("clubs", clubs.getClubs());
        model.addAttribute("activePage", "admin");
        return "admin";
    }
    @PostMapping("/users/{userId}/role")
    public String assignSiteRole(@PathVariable Long userId, @RequestParam SiteRole role) {
        try {
            admin.changeSiteRole(current.require(), userId, role);
            return "redirect:/admin?roleUpdated";
        } catch (IllegalArgumentException ex) {
            return "redirect:/admin?roleError";
        }
    }
}
