package com.example.vacation_home_listings_microservice.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.example.vacation_home_listings_microservice.entity.LisitingProjection;
import com.example.vacation_home_listings_microservice.entity.Listings;
import com.example.vacation_home_listings_microservice.repository.ListingsRepository;

@Component
public class ListingsService {
    @Autowired
    private ListingsRepository listingsRepository;

    public Optional<Listings> findById(String id) {
        return listingsRepository.findById(id);
    }

    public Page<Listings> getListings(int page, int size) {
        return listingsRepository.findAll(PageRequest.of(page, size));
    }

    public Page<LisitingProjection> getListingProjection(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return listingsRepository.findAllBy(pageable);
    }

    public Listings findByListingName(String name) {
        return listingsRepository.findByName(name);
    }

    public void saveListing(Listings listing) {
        listingsRepository.save(listing);
    }

    public void deleteById(String id) {
        listingsRepository.deleteById(id);
    }

}
