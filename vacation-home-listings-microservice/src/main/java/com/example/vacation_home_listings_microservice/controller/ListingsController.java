package com.example.vacation_home_listings_microservice.controller;

import java.time.LocalDateTime;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.vacation_home_listings_microservice.entity.LisitingProjection;
import com.example.vacation_home_listings_microservice.entity.Listings;
import com.example.vacation_home_listings_microservice.entity.Review;
import com.example.vacation_home_listings_microservice.service.IdGenerator;
import com.example.vacation_home_listings_microservice.service.ListingsService;
import com.mongodb.client.result.UpdateResult;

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

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private IdGenerator idGenerator;

    @GetMapping("id/{listingId}")
    public Listings getListingById(@PathVariable String listingId) {
        return listingsService.findById(listingId).orElse(null);
    }

    @GetMapping("overview")
    public List<LisitingProjection> getLisitingProjection(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return listingsService.getListingProjection(page, size).getContent();
    }

    @GetMapping("name/{listingName}")
    public Listings getListingByName(@PathVariable String listingName) {
        Listings listing = listingsService.findByListingName(listingName);
        return listing;
    }

    @GetMapping("reviews/{listingId}")
    public List<Review> getListingReviewsById(@PathVariable String listingId) {
        Listings listing = listingsService.findById(listingId).orElse(null);
        return listing.getReviews();
    }

    @GetMapping("review/{reviewId}")
    public Review getReviewById(@PathVariable String reviewId) {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.unwind("reviews"), Aggregation.match(Criteria.where("reviews._id").is(reviewId)),
                Aggregation.replaceRoot("reviews"));

        AggregationResults<Review> results = mongoTemplate.aggregate(agg, "listingsAndReviews", Review.class);
        Review review = results.getUniqueMappedResult();
        return review;
    }

    @GetMapping("reviewer-name/{reviewerName}")
    public List<Review> getReviewByReviewerName(@PathVariable String reviewerName) {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.unwind("reviews"),
                Aggregation.match(Criteria.where("reviews.reviewer_name").is(reviewerName)),
                Aggregation.replaceRoot("reviews"));

        AggregationResults<Review> results = mongoTemplate.aggregate(agg, "listingsAndReviews", Review.class);
        List<Review> review = results.getMappedResults();
        return review;
    }

    @GetMapping
    public List<Listings> getListings(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return listingsService.getListings(page, size).getContent();
    }

    @GetMapping("/search")
    public List<Listings> searchProducts(@RequestParam String name) {
        return listingsService.searchByName(name);
    }

    @GetMapping("/sorted")
    public Page<Listings> getSortedProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String order) {
        return listingsService.getProductsSortedByPrice(page, size, order);
    }

    @PutMapping("/{listingId}")
    public void addReviewByListingId(@PathVariable String listingId, @RequestBody Review review) {
        Listings listing = listingsService.findById(listingId).orElse(null);
        review.setListing_id(listingId);
        review.setDate(LocalDateTime.now());
        review.setId(idGenerator.getReviewNextId());
        listing.getReviews().add(review);
        listingsService.saveListing(listing);
    }

    @PostMapping
    public Listings saveListing(@RequestBody Listings listing) {
        listing.setId(idGenerator.getListingNextId());
        listingsService.saveListing(listing);
        return listing;
    }

    @DeleteMapping("id/{listingId}")
    public boolean deleteListingById(@PathVariable String listingId) {
        listingsService.deleteById(listingId);
        return true;

    }

    @DeleteMapping("review-id/{reviewId}")
    public boolean deleteReviewById(@PathVariable String reviewId) {
        Query query = Query.query(Criteria.where("reviews._id").is(reviewId));

        Update update = new Update().pull("reviews", Query.query(Criteria.where("_id").is(reviewId)));

        UpdateResult result = mongoTemplate.updateFirst(query, update, "listingsAndReviews");
        return true;
    }

    @DeleteMapping("reviewer-name/{reviewerName}")
    public boolean deleteReviewByName(@PathVariable String reviewerName) {
        Query query = Query.query(Criteria.where("reviews.reviewer_name").is(reviewerName));

        Update update = new Update().pull("reviews", Query.query(Criteria.where("reviewer_name").is(reviewerName)));

        UpdateResult result = mongoTemplate.updateFirst(query, update, "listingsAndReviews");
        return true;
    }
}
