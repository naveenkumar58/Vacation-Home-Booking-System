package com.example.vacation_home_listings_microservice.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.vacation_home_listings_microservice.entity.LisitingProjection;
import com.example.vacation_home_listings_microservice.entity.Listings;

public interface ListingsRepository extends MongoRepository<Listings, String> {

    Listings findByName(String name);

    Page<LisitingProjection> findAllBy(Pageable pageable);

    List<Listings> searchByName(String name);

    Page<Listings> findAll(Pageable pageable);

}
