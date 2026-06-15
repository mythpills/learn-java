package com.example.toyproject.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal; // ➕ NEED THIS ROCK

@FeignClient(name = "tax-service", url = "https://api.mathjs.org/v4/")
public interface TaxClient {

    @GetMapping
    String getTaxRate(@RequestParam("expr") String expression);
}