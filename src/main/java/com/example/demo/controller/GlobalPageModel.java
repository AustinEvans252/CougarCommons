package com.example.demo.controller;

import com.example.demo.service.CurrentStudent;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalPageModel {
    private final CurrentStudent current;
    public GlobalPageModel(CurrentStudent current) { this.current=current; }
    @ModelAttribute("currentStudent")
    public Object currentStudent() { return current.get(); }
}
