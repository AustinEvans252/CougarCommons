package com.example.demo.controller;

import com.example.demo.form.AnnouncementForm;
import com.example.demo.model.*;
import com.example.demo.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
/**
 * Handles announcement feed browsing and searching, post creation form
 * submissions, and authorized post removal by delegating to announcement and
 * moderation services.
 */
@Controller
@RequestMapping("/posts")
public class AnnouncementController {
    private final AnnouncementService posts;
    private final ClubService clubs;
    private final ClubManagementFacade facade;
    private final CurrentStudent current;
    private final CommunityModerationService moderation;
    public AnnouncementController(AnnouncementService posts, ClubService clubs, ClubManagementFacade facade,
                                  CurrentStudent current, CommunityModerationService moderation) {
        this.posts=posts; this.clubs=clubs; this.facade=facade; this.current=current; this.moderation=moderation;
    }
    @GetMapping
    public String feed(@RequestParam(required=false) String q,Model model) {
        model.addAttribute("activePage","posts");
        model.addAttribute("q",q==null?"":q);
        model.addAttribute("posts",posts.getFeed(current.get(),q));
        model.addAttribute("moderation",moderation);
        return "posts";
    }
    @GetMapping("/new")
    public String newPost(@RequestParam(required=false) Long clubId,Model model) {
        AnnouncementForm form=new AnnouncementForm();
        if (clubId!=null && clubs.isMember(current.require(),clubId)) form.setClubId(clubId);
        else if (!clubs.getEnrolledClubs(current.require()).isEmpty()) form.setClubId(clubs.getEnrolledClubs(current.require()).get(0).getClubId());
        model.addAttribute("announcementForm",form);
        if (!clubs.isLeaderOfAnyClub(current.require()) && !current.require().isSiteAdmin()) form.setVisibility(Visibility.MEMBERS);
        addFormModel(model);
        return "post-form";
    }
    @PostMapping
    public String create(@Valid @ModelAttribute("announcementForm") AnnouncementForm form,
                         BindingResult errors,Model model) {
        if (errors.hasErrors()) { addFormModel(model); return "post-form"; }
        Announcement created;
        try { created = facade.publishAnnouncementWorkflow(current.require().getUserId(),form); }
        catch (IllegalArgumentException ex) {
            errors.reject("announcement",ex.getMessage());
            addFormModel(model);
            return "post-form";
        }
        if (created.getClub() != null) return "redirect:/clubs/"+created.getClub().getClubId()+"?published";
        return "redirect:/posts?published";
    }
    @PostMapping("/{postId}/delete")
    public String remove(@PathVariable Long postId, @RequestParam(required=false) String reason,
                         @RequestParam(required=false) String returnTo,
                         @RequestParam(required=false) Long clubId) {
        Student actor = current.require();
        try {
            Long clubIdFromPost = moderation.removePost(actor, postId, reason);
            if ("admin".equals(returnTo) && actor.isSiteAdmin()) return "redirect:/admin?postRemoved";
            if ("manager".equals(returnTo) && clubId != null && clubId.equals(clubIdFromPost))
                return "redirect:/clubs/" + clubId + "/manage?postRemoved";
            if ("club".equals(returnTo) && clubIdFromPost != null) return "redirect:/clubs/" + clubIdFromPost + "?postRemoved";
            return "redirect:/posts?removed";
        } catch (IllegalArgumentException ex) {
            if ("admin".equals(returnTo) && actor.isSiteAdmin()) return "redirect:/admin?moderationError";
            if ("manager".equals(returnTo) && clubId != null) return "redirect:/clubs/" + clubId + "/manage?moderationError";
            return "redirect:/posts?moderationError";
        }
    }
    private void addFormModel(Model model) {
        model.addAttribute("activePage","posts");
        model.addAttribute("myClubs",clubs.getEnrolledClubs(current.require()));
        model.addAttribute("canPostPublic",current.require().isSiteAdmin() || clubs.isLeaderOfAnyClub(current.require()));
    }
}
