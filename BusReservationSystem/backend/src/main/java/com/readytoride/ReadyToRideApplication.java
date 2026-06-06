package com.readytoride;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ReadyToRideApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReadyToRideApplication.class, args);
    }
}
