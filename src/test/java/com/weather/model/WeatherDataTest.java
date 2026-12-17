package com.weather.model;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WeatherDataTest {
    
    @Test 
    void testWeatherDataConstuructor() {

        WeatherData weather = new WeatherData("Pune",28.5,"Cloudy", 65, 12.5);

        assertEquals("Pune", weather.getCity());
        assertEquals(28.5, weather.getTemperature());
        assertEquals("Cloudy", weather.getCondition());
        assertEquals(65, weather.getHumidity());
        assertEquals(12.5, weather.getWindSpeed());
    }

    @Test
    void testWeatherDataSetters() {
        WeatherData weather = new WeatherData();

        weather.setCity("Mumbai");
        weather.setTemperature(30.0);
        weather.setCondition("Sunny");
        weather.setHumidity(70);
        weather.setWindSpeed(15.0);

        assertEquals("Mumbai", weather.getCity());
        assertEquals(30.0, weather.getTemperature());
        assertEquals("Sunny", weather.getCondition());
        assertEquals(70, weather.getHumidity());
        assertEquals(15.0, weather.getWindSpeed());
    }
}
