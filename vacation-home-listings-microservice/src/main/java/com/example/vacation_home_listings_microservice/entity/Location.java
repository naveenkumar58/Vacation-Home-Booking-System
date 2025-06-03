package com.example.vacation_home_listings_microservice.entity;

import java.util.List;

public class Location {
    private String type;
    private List<Double> coordinates;
    private boolean is_location_exact;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<Double> getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(List<Double> coordinates) {
        this.coordinates = coordinates;
    }

    public boolean isIs_location_exact() {
        return is_location_exact;
    }

    public void setIs_location_exact(boolean is_location_exact) {
        this.is_location_exact = is_location_exact;
    }
}
