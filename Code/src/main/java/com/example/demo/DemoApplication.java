package com.example.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Serves as the entry point for the CougarCommons Spring Boot
 * application. Initializes the Spring application context and
 * starts the embedded web server.
 */
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) throws IOException {
        // H2 stores local prototype records here across restarts.
        Files.createDirectories(Path.of("data"));
        SpringApplication.run(DemoApplication.class, args);
    }
}
