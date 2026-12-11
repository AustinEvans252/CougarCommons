package com.example.demo.controller;

import com.example.demo.form.RegistrationForm;
import com.example.demo.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
/**
 * Handles registration and login page requests, validates registration
 * submissions, and establishes an authenticated security context after
 * successful registration.
 */
@Controller
public class AuthController {
    private final StudentService students;
    private final UserDetailsService userDetailsService;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(StudentService students, UserDetailsService userDetailsService,
                          SecurityContextRepository securityContextRepository) {
        this.students = students;
        this.userDetailsService = userDetailsService;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult errors,
                           HttpServletRequest request,
                           HttpServletResponse response,
                           RedirectAttributes redirectAttributes) {
        if (errors.hasErrors()) return "register";
        try {
            var registered = students.register(form);
            // Registration established the student's identity. Start a new authenticated
            // session immediately, and save it for the next request after the redirect.
            var details = userDetailsService.loadUserByUsername(registered.getEmail());
            var authentication = UsernamePasswordAuthenticationToken.authenticated(
                details, null, details.getAuthorities());
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            request.getSession(true);
            request.changeSessionId(); // Prevent reuse of a pre-registration session ID.
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);
            redirectAttributes.addFlashAttribute("registrationSuccess", true);
            return "redirect:/"; // PRG: render Home through a fresh GET, never the POST body.
        } catch (IllegalArgumentException e) {
            errors.reject("registration", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String login() { return "login"; }
}
