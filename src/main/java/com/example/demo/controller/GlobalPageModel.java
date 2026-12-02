package com.example.demo.controller;

import com.example.demo.service.CurrentStudent;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalPageModel {
    private final CurrentStudent current;
    private final com.example.demo.service.ClubService clubs;
    public GlobalPageModel(CurrentStudent current, com.example.demo.service.ClubService clubs) {
        this.current=current; this.clubs=clubs;
    }
    @ModelAttribute("canPostPublicNav")
    public boolean canPostPublicNav(){
        var student=current.get();
        return student!=null && (student.isSiteAdmin() || clubs.isLeaderOfAnyClub(student));
    }
    @ModelAttribute("managedClubsNav")
    public Object managedClubsNav() { return clubs.getManagedClubs(current.get()); }
    @ModelAttribute("currentStudent")
    public Object currentStudent() { return current.get(); }
}
