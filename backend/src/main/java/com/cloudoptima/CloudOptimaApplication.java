package com.cloudoptima;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CloudOptimaApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudOptimaApplication.class, args);
    }
}
