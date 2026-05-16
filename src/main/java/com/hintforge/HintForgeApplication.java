package com.hintforge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * HintForge - AI-Powered LeetCode Hint Generator
 *
 * Entry point for the Spring Boot application.
 * @SpringBootApplication combines:
 *   - @Configuration (marks as config source)
 *   - @EnableAutoConfiguration (auto-configures Spring)
 *   - @ComponentScan (scans this package for beans)
 */
@SpringBootApplication
public class HintForgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(HintForgeApplication.class, args);
        System.out.println("======================================");
        System.out.println("  HintForge API is up and running!");
        System.out.println("  POST http://localhost:8080/api/hints/generate");
        System.out.println("======================================");
    }
}
