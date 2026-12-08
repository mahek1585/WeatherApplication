
package com.weather.model;

public class CityLocation {

    private String city;
    private double latitude;
    private double longitude;

    // Parameterized Constructor
    public CityLocation(String city, double latitude, double longitude) {
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters
    public String getCity() {
        return city;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
