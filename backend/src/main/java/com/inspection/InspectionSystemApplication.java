package com.inspection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InspectionSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(InspectionSystemApplication.class, args);
    }
}