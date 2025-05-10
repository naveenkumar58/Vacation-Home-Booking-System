package com.example.vacation_home_listings_microservice.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.vacation_home_listings_microservice.entity.Listings;
import com.example.vacation_home_listings_microservice.entity.Review;
import com.example.vacation_home_listings_microservice.service.ListingsService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/listings")
public class ListingsController {
    @Autowired
    private ListingsService listingsService;

    @GetMapping("id/{listingId}")
    public Listings getListingById(@PathVariable String listingId) {
        return listingsService.findById(listingId).orElse(null);
    }

    @GetMapping("name/{listingName}")
    public Listings getListingByName(@PathVariable String listingName) {
        Listings listing = listingsService.findByListingName(listingName);
        return listing;
    }

    @GetMapping("review/{listingId}")
    public List<Review> getListingReviews(@PathVariable String listingId) {
        Listings listing = listingsService.findById(listingId).orElse(null);
        return listing.getReviews();
    }

    @PutMapping("review/{listingId}")
    public void addReview(@PathVariable String listingId, @RequestBody Review review) {
        Listings listing = listingsService.findById(listingId).orElse(null);
        review.setListing_id(listingId);
        review.setDate(LocalDateTime.now());
        listing.getReviews().add(review);
        listingsService.saveListing(listing);
    }

    @GetMapping
    public List<Listings> getAll() {
        return listingsService.getAll();
    }

    @PostMapping
    public Listings saveListing(@RequestBody Listings listing) {
        listingsService.saveListing(listing);
        return listing;
    }

    @DeleteMapping("id/{listingId}")
    public boolean deleteListingById(@PathVariable String listingId) {
        listingsService.deleteById(listingId);
        return true;

    }

}
