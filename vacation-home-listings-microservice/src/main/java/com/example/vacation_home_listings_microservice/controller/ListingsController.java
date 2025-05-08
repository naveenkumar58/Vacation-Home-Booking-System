package com.example.vacation_home_listings_microservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import com.example.vacation_home_listings_microservice.service.ListingsService;

@RestController
public class ListingsController {
    @Autowired
    private ListingsService listingsService;
    
}
