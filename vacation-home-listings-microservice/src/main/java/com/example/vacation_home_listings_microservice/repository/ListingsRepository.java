package com.example.vacation_home_listings_microservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.vacation_home_listings_microservice.entity.LisitingProjection;
import com.example.vacation_home_listings_microservice.entity.Listings;

public interface ListingsRepository extends MongoRepository<Listings, String> {

    Listings findByName(String name);

    Page<LisitingProjection> findAllBy(Pageable pageable);

}
