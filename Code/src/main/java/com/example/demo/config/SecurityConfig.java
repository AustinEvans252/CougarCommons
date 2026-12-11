package com.example.demo.config;

import com.example.demo.repository.StudentRepository;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
/**
 * Configures Spring Security for CougarCommons, including BCrypt password
 * encoding, student account lookup, session-backed security contexts, route
 * authorization, login, logout, and access-denied handling.
 */
@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService userDetailsService(StudentRepository students) {
        return email -> {
            var student = students.findByEmailIgnoreCase(email)
               .orElseThrow(() -> new UsernameNotFoundException("No matching student"));
            return new org.springframework.security.core.userdetails.User(
                student.getEmail(), student.getPasswordHash(), List.of(
                    new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + student.getRole())));
        };
    }

    @Bean SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                  SecurityContextRepository contextRepository) throws Exception {
        http.securityContext(context -> context.securityContextRepository(contextRepository))
            .authorizeHttpRequests(auth -> auth
            .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico", "/", "/login", "/register", "/access-denied", "/error").permitAll()
            .requestMatchers("/admin", "/admin/**").hasRole("SITE_ADMIN")
            .requestMatchers(HttpMethod.POST, "/posts/*/delete", "/posts/*/report", "/reports/*/review",
                "/events/*/save", "/events/*/remove", "/calendar/privacy", "/clubs/*/members/*/role",
                "/clubs/*/members/*/remove", "/clubs/*/manage/finances").authenticated()
            .requestMatchers("/manage/clubs", "/clubs/*/manage").authenticated()
            .requestMatchers("/posts/new", "/events/new", "/dashboard", "/calendar", "/students/*").authenticated()
            .requestMatchers(HttpMethod.POST, "/posts", "/events", "/clubs/*/join", "/clubs/*/leave").authenticated()
            .requestMatchers(HttpMethod.GET, "/posts", "/clubs", "/clubs/*", "/events", "/events/*").permitAll()
            .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").usernameParameter("email")
                .defaultSuccessUrl("/", true).failureUrl("/login?error").permitAll())
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/?logout"))
            .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));
        return http.build();
    }
}
