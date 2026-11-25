package com.example.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) throws IOException {
        // H2 stores local prototype records here across restarts.
        Files.createDirectories(Path.of("data"));
        SpringApplication.run(DemoApplication.class, args);
    }
}
