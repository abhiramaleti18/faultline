package com.faultline;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class FaultlineBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                FaultlineBackendApplication.class, args
        );
    }
}