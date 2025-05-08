package com.example.vacation_home_listings_microservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.vacation_home_listings_microservice.repository.ListingsRepository;

@Component
public class ListingsService {
    @Autowired
    private ListingsRepository listingsRepository;
}
