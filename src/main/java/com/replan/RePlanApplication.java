package com.replan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class RePlanApplication {
    public static void main(String[] args) {
        SpringApplication.run(RePlanApplication.class, args);
    }
}
