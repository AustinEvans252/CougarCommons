package com.example.demo.controller;

import com.example.demo.form.RegistrationForm;
import com.example.demo.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final StudentService students;
    public AuthController(StudentService students) { this.students=students; }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult errors) {
        if (errors.hasErrors()) return "register";
        try { students.register(form); }
        catch (IllegalArgumentException e) {
            errors.reject("registration",e.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }
    @GetMapping("/login")
    public String login() { return "login"; }
}
