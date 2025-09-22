package com.example.moviemcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MovieMcpApplication {
    public static void main(String[] args) {
        // If --mcp flag is present, disable web server
        if (args.length > 0 && "--mcp".equals(args[0])) {
            System.setProperty("spring.main.web-application-type", "none");
        }
        SpringApplication.run(MovieMcpApplication.class, args);
    }
}