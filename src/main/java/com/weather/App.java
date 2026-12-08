
package com.weather;

import com.weather.service.WeatherService;
import com.weather.model.WeatherData;
import com.weather.model.CityLocation;
import java.util.Scanner;

public class App {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        WeatherService weatherService = new WeatherService();

        // Step 1: Search city
        // String cityResponse = weatherService.searchCity("Pune");
        // String cityResponse = weatherService.searchCity("Mumbai");
        System.out.print("Enter city name: ");
        String city = scanner.nextLine().trim();        
        
        if (city.trim().isEmpty()) {
            System.out.println("City name cannot be empty.");
            return;
        }

        String cityResponse;

        try {
            cityResponse = weatherService.searchCity(city);
        } catch (Exception e) {
            System.out.println("Unable to connect to the server. Please check your internet connection.");
            System.out.println("Error: " + e.getMessage());
            return;
        }

        // Step 2: Extract city location
        CityLocation location = weatherService.parseCityLocation(cityResponse);

        if (location == null) {
            System.out.println("City not found. Please enter a valid city name.");
            return;
        }

        System.out.println("City: " + location.getCity());
        System.out.println("Latitude: " + location.getLatitude());
        System.out.println("Longitude: " + location.getLongitude());

        // Step 3: Fetch weather using automatic coordinates
        String weatherResponse = weatherService.getWeather(
                location.getLatitude(),
                location.getLongitude()
        );

        // Step 4: Parse weather JSON
        WeatherData weather = weatherService.parseWeather(weatherResponse);

        // Step 5: Display weather report
        System.out.println("\nWeather Report");
        System.out.println("City: " + location.getCity());
        System.out.println("Temperature: " + weather.getTemperature() + " °C");
        System.out.println("Humidity: " + weather.getHumidity() + " %");
        System.out.println("Condition: " + weather.getCondition());
        System.out.println("Wind Speed: " + weather.getWindSpeed() + " km/h");
    }
}
