package com.example.vacation_home_listings_microservice.service;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

@Component
public class IdGenerator {
    private final AtomicLong reviewCounter = new AtomicLong(58663741); // Start from your base ID

    public String getReviewNextId() {
        return String.valueOf(reviewCounter.getAndIncrement());
    }
}
