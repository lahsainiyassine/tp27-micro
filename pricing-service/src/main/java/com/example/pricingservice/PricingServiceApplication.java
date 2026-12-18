package com.example.pricingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ThreadLocalRandom;

@SpringBootApplication
public class PricingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PricingServiceApplication.class, args);
    }
}

@RestController
@RequestMapping("/api/prices")
class PricingController {
    @GetMapping("/{bookId}")
    public double price(@PathVariable long bookId, @RequestParam(defaultValue = "false") boolean fail) {
        if (fail || ThreadLocalRandom.current().nextInt(100) < 30) {
            throw new IllegalStateException("Pricing failure simulated");
        }
        return 50.0 + (bookId % 10) * 5.0;
    }
}
