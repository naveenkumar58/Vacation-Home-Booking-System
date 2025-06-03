package com.example.vacation_home_listings_microservice.service;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

@Component
public class IdGenerator {
    private final AtomicLong reviewCounter = new AtomicLong(58663741);

    private final AtomicLong listingCounter = new AtomicLong(20275354);

    public String getReviewNextId() {
        return String.valueOf(reviewCounter.getAndIncrement());
    }

    public String getListingNextId() {
        return String.valueOf(listingCounter.getAndIncrement());
    }
}
