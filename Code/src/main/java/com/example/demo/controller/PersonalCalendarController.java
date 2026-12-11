package com.example.demo.controller;
import com.example.demo.model.*;
import com.example.demo.service.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
/**
 * Handles personal calendar display, privacy updates, saving and removing
 * events, and student profile calendar views subject to the owner's visibility
 * preference.
 */
@Controller
public class PersonalCalendarController {
    private final CurrentStudent current;
    private final PersonalCalendarService personal;
    private final CalendarGridBuilder grids;
    private final StudentService students;
    public PersonalCalendarController(CurrentStudent current,PersonalCalendarService personal,
                                      CalendarGridBuilder grids,StudentService students){
        this.current=current;this.personal=personal;this.grids=grids;this.students=students;
    }
    @GetMapping("/calendar")
    public String mine(@RequestParam(required=false) String month,
                       @RequestParam(defaultValue="false") boolean showClubEvents,Model model){
        Student student=current.require();
        var saved=personal.saved(student);
        var suggestions=showClubEvents?personal.clubSuggestions(student):List.<Activity>of();
        model.addAttribute("activePage","calendar");
        model.addAttribute("calendar",grids.build(month,saved,suggestions));
        model.addAttribute("myEvents",saved);
        model.addAttribute("suggestions",suggestions);
        model.addAttribute("showClubEvents",showClubEvents);
        model.addAttribute("calendarPublic",student.isCalendarPublic());
        return "calendar";
    }
    @PostMapping("/calendar/privacy")
    public String privacy(@RequestParam(defaultValue="false") boolean publicCalendar){
        students.setCalendarPublic(current.require(),publicCalendar);
        return "redirect:/calendar?privacySaved";
    }
    @PostMapping("/events/{activityId}/save")
    public String add(@PathVariable Long activityId,@RequestParam(required=false) String returnTo){
        personal.add(current.require(),activityId);
        return "calendar".equals(returnTo)?"redirect:/calendar?saved":"redirect:/events/"+activityId+"?saved";
    }
    @PostMapping("/events/{activityId}/remove")
    public String remove(@PathVariable Long activityId,@RequestParam(required=false) String returnTo){
        personal.remove(current.require(),activityId);
        return "calendar".equals(returnTo)?"redirect:/calendar?removed":"redirect:/events/"+activityId+"?removed";
    }
    @GetMapping("/students/{userId}")
    public String profile(@PathVariable Long userId,@RequestParam(required=false) String month,Model model){
        Student viewer=current.require();
        Student subject=students.require(userId);
        boolean own=viewer.getUserId().equals(subject.getUserId());
        boolean show=own||subject.isCalendarPublic();
        model.addAttribute("activePage","profile");
        model.addAttribute("profileStudent",subject);
        model.addAttribute("ownProfile",own);
        model.addAttribute("calendarVisible",show);
        if(show){
            var shared=personal.savedIds(viewer);
            var events=personal.saved(subject);
            model.addAttribute("calendar",grids.build(month,events,List.of()));
            model.addAttribute("profileEvents",events);
            model.addAttribute("commonIds",shared);
        }
        return "student-profile";
    }
}
