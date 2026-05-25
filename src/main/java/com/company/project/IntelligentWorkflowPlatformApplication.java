package com.company.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class IntelligentWorkflowPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntelligentWorkflowPlatformApplication.class, args);
    }
}
