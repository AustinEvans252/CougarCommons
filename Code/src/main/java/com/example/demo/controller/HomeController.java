package com.example.demo.controller;

import com.example.demo.model.Student;
import com.example.demo.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
/**
 * Handles the home page, student dashboard, and access-denied page, assembling
 * club, event, and announcement information for the relevant views.
 */
@Controller
public class HomeController {
    private final CurrentStudent current;
    private final ClubService clubs;
    private final EventService events;
    private final AnnouncementService posts;
    public HomeController(CurrentStudent current, ClubService clubs, EventService events, AnnouncementService posts) {
        this.current=current; this.clubs=clubs; this.events=events; this.posts=posts;
    }
    @GetMapping("/")
    public String home(Model model) {
        Student student = current.get();
        model.addAttribute("activePage", "home");
        model.addAttribute("clubs", clubs.getClubs().stream().limit(3).toList());
        model.addAttribute("events", events.getActivitiesForUser(student).stream().limit(3).toList());
        model.addAttribute("posts", posts.getFeed(student,null).stream().limit(3).toList());
        model.addAttribute("clubCount", clubs.getClubs().size());
        return "index";
    }
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Student student = current.require();
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("myClubs", clubs.getEnrolledClubs(student));
        model.addAttribute("myPosts", posts.getMyPosts(student));
        model.addAttribute("myEvents", events.getCreatedActivities(student));
        return "dashboard";
    }
    @GetMapping("/access-denied")
    public String denied() { return "access-denied"; }
}
