package com.example.demo.controller;

import com.example.demo.form.AnnouncementForm;
import com.example.demo.model.*;
import com.example.demo.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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
        model.addAttribute("announcementForm",form);
        addFormModel(model);
        return "post-form";
    }
    @PostMapping
    public String create(@Valid @ModelAttribute("announcementForm") AnnouncementForm form,
                         BindingResult errors,Model model) {
        if (errors.hasErrors()) { addFormModel(model); return "post-form"; }
        try { facade.publishAnnouncementWorkflow(current.require().getUserId(),form); }
        catch (IllegalArgumentException ex) {
            errors.reject("announcement",ex.getMessage());
            addFormModel(model);
            return "post-form";
        }
        return "redirect:/posts?published";
    }
    @PostMapping("/{postId}/delete")
    public String remove(@PathVariable Long postId, @RequestParam(required=false) String reason,
                         @RequestParam(required=false) String returnTo) {
        Student actor = current.require();
        try {
            Long clubId = moderation.removePost(actor, postId, reason);
            if ("admin".equals(returnTo) && actor.isSiteAdmin()) return "redirect:/admin?postRemoved";
            if ("club".equals(returnTo) && clubId != null) return "redirect:/clubs/" + clubId + "?postRemoved";
            return "redirect:/posts?removed";
        } catch (IllegalArgumentException ex) {
            if ("admin".equals(returnTo) && actor.isSiteAdmin()) return "redirect:/admin?moderationError";
            return "redirect:/posts?moderationError";
        }
    }
    private void addFormModel(Model model) {
        model.addAttribute("activePage","posts");
        model.addAttribute("myClubs",clubs.getEnrolledClubs(current.require()));
    }
}
