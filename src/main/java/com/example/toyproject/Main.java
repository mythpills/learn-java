package com.example.toyproject;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients     // POWER SWITCH 1: Turns on your TaxClient Axios-style fetchers
@EnableAsync           // POWER SWITCH 2: Turns on background thread workers for @Async
@EnableCaching         // POWER SWITCH 3: Turns on your in-memory performance cache
@EnableScheduling // ➕ ENABLE THE ENGINE CLOCK
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}