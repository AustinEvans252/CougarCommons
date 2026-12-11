package com.example.demo.controller;

import com.example.demo.form.ActivityForm;
import com.example.demo.model.*;
import com.example.demo.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
/**
 * Handles event listing, event detail pages, and event creation requests,
 * delegating visibility and publishing rules to services and exposing saved-
 * event status.
 */
@Controller
@RequestMapping("/events")
public class CalendarController {
    private final EventService events;
    private final ClubService clubs;
    private final ClubManagementFacade facade;
    private final CurrentStudent current;
    private final PersonalCalendarService personal;
    public CalendarController(EventService events, ClubService clubs, ClubManagementFacade facade, CurrentStudent current,PersonalCalendarService personal) {
        this.events=events; this.clubs=clubs; this.facade=facade; this.current=current;this.personal=personal;
    }
    @GetMapping
    public String viewPersonalCalendar(Model model) {
        model.addAttribute("activePage","events");
        model.addAttribute("events",events.getActivitiesForUser(current.get()));
        return "events";
    }
    @GetMapping("/{activityId}")
    public String detail(@PathVariable Long activityId, Model model) {
        model.addAttribute("activePage","events");
        model.addAttribute("event",events.requireVisible(activityId,current.get()));
        model.addAttribute("eventSaved",personal.isSaved(current.get(),activityId));
        return "event-detail";
    }
    @GetMapping("/new")
    public String newEvent(@RequestParam(required=false) Long clubId, Model model) {
        ActivityForm form=new ActivityForm();
        if (clubId!=null && clubs.isMember(current.require(),clubId)) form.setClubId(clubId);
        model.addAttribute("activityForm",form);
        addFormModel(model);
        return "event-form";
    }
    @PostMapping
    public String createEvent(@Valid @ModelAttribute("activityForm") ActivityForm form, BindingResult errors, Model model) {
        if (errors.hasErrors()) { addFormModel(model); return "event-form"; }
        try {
            Activity created=facade.publishEventWorkflow(current.require().getUserId(),form);
            return "redirect:/events/"+created.getActivityId()+"?created";
        } catch (IllegalArgumentException ex) {
            errors.reject("activity",ex.getMessage());
            addFormModel(model);
            return "event-form";
        }
    }
    private void addFormModel(Model model) {
        model.addAttribute("activePage","events");
        model.addAttribute("myClubs",clubs.getEnrolledClubs(current.require()));
    }
}
