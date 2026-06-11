package com.example.gian;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GianApplication {

    public static void main(String[] args) {
        SpringApplication.run(GianApplication.class, args);
    }
}


