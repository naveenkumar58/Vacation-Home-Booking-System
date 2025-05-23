package com.example.vacation_home_listings_microservice.entity;

public interface LisitingProjection {
    String getName();

    float getPrice();

    Image getImages();

    Address getAddress();
}
