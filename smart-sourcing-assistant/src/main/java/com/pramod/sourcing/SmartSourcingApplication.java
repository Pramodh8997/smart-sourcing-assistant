package com.pramod.sourcing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartSourcingApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartSourcingApplication.class, args);
    }
}
