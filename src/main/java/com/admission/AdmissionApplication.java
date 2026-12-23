package com.admission;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AdmissionApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdmissionApplication.class, args);
        System.out.println("\n========================================");
        System.out.println(" College Admission Management Started");
        System.out.println(" Open: http://localhost:8080");
        System.out.println(" H2 Console: http://localhost:8080/h2-console");
        System.out.println(" Default Admin: admin@college.edu / admin123");
        System.out.println("========================================\n");
    }
}
