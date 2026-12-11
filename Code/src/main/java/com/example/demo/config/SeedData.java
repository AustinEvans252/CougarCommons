package com.example.demo.config;

import com.example.demo.model.Club;
import com.example.demo.repository.ClubRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * Populates the club repository with sample campus clubs at application
 * startup when no clubs are already stored.
 */
@Configuration
public class SeedData {
    @Bean ApplicationRunner sampleClubs(ClubRepository repository) {
        return args -> {
            if (repository.count()!=0) return;
            repository.save(new Club("Coding Collective", "Build software together, swap project ideas, and practice coding with fellow students.", "Technology"));
            repository.save(new Club("Campus Green Team", "Share sustainability ideas, organize campus cleanups, and learn about environmental projects.", "Community"));
            repository.save(new Club("Creative Arts Circle", "Connect through illustration, photography, design, and collaborative creative showcases.", "Arts & Culture"));
            repository.save(new Club("Tabletop & Game Society", "Meet students through tabletop games, game design discussions, and casual group activities.", "Recreation"));
        };
    }
}
