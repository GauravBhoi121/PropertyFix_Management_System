package com.propertyfix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PropertyfixApplication {

    public static void main(String[] args) {
        SpringApplication.run(PropertyfixApplication.class, args);

        System.out.println("\n==========================================");
        System.out.println("  PropertyFix started → http://localhost:8080");
        System.out.println("  H2 Console         → http://localhost:8080/h2-console");
        System.out.println("  API Docs           → http://localhost:8080/api");
        System.out.println("==========================================\n");
    }
}