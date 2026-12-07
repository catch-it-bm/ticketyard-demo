package com.ticketyard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TicketyardApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketyardApplication.class, args);
    }
}
