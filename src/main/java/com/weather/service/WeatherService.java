package com.weather.service;
import java.net.http.HttpClient;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.model.WeatherData;
import com.weather.model.CityLocation;


public class WeatherService {

    private HttpClient httpClient;

    public WeatherService(){
        httpClient = HttpClient.newHttpClient();
    }

    
    public String searchCity(String city) throws IOException, InterruptedException {

        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);

        String url = "https://geocoding-api.open-meteo.com/v1/search?name="
                + encodedCity + "&count=1";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException("Weather API failed: " + response.statusCode());
        }

        return response.body();
    }

    public CityLocation  parseCityLocation(String json) throws IOException{
        
        ObjectMapper objectMapper = new ObjectMapper();

        JsonNode root = objectMapper.readTree(json);

        JsonNode results = root.get("results");

        if (results == null || results.isEmpty()) {
            return null;
        }

        JsonNode cityData = results.get(0);

        String city = cityData.get("name").asText();
        double latitude = cityData.get("latitude").asDouble();
        double longitude = cityData.get("longitude").asDouble();

        CityLocation location = new CityLocation(
                city, latitude, longitude
        );

        return location;
    }

    public String getWeather(double latitude, double longitude) throws IOException,InterruptedException{

        String url = "https://api.open-meteo.com/v1/forecast"
                    +"?latitude=" + latitude
                    +"&longitude=" + longitude
                    +"&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m";
               
        System.out.println("Weather API URL: " + url);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
                
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
    throw new IOException("Weather API failed: " + response.statusCode());
}        

        return response.body();
    }

    public WeatherData parseWeather(String json) throws IOException {

        ObjectMapper objectMapper = new ObjectMapper();

        JsonNode root = objectMapper.readTree(json);

        JsonNode current = root.get("current");

        double temperature = current.get("temperature_2m").asDouble();
        int humidity = current.get("relative_humidity_2m").asInt();
        int weatherCode = current.get("weather_code").asInt();
        double windSpeed = current.get("wind_speed_10m").asDouble();

        System.out.println("Temperature: " + temperature);
        System.out.println("Humidity: " + humidity);
        System.out.println("Weather Code: " + weatherCode);
        System.out.println("Wind Speed: " + windSpeed);

        WeatherData weather = new WeatherData();

        weather.setTemperature(temperature);
        weather.setHumidity(humidity);
        weather.setWindSpeed(windSpeed);
        weather.setCondition(getWeatherCondition(weatherCode));

        return weather;
    }
    
    private String getWeatherCondition(int code) {

        if (code == 0) {
            return "Clear Sky";
        } else if (code >= 1 && code <= 3) {
            return "Cloudy";
        } else if (code == 45 || code == 48) {
            return "Foggy";
        } else if (code >= 51 && code <= 67) {
            return "Rainy";
        } else if (code >= 71 && code <= 77) {
            return "Snowy";
        } else if (code >= 80 && code <= 82) {
            return "Rain Showers";
        } else if (code == 85 || code == 86) {
            return "Snowy";
        } else if (code == 95 || code == 96 || code == 99) {
            return "Thunderstorm";
        }

        return "Unknown";
    }
}
