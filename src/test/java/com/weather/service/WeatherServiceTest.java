package com.weather.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

import com.weather.model.WeatherData;

public class WeatherServiceTest {

    @Test
    void testClearSkyCondition() throws Exception {

        WeatherService service = new WeatherService();

        String json = """
                {
                    "current": {
                        "temperature_2m": 28.5,
                        "relative_humidity_2m": 65,
                        "weather_code": 0,
                        "wind_speed_10m": 12.5
                    }
                }
                """;

        WeatherData weather = service.parseWeather(json);

        assertEquals("Clear Sky", weather.getCondition());
    }

    @ParameterizedTest
    @CsvSource({
        "2, Cloudy",
        "45, Foggy",
        "61, Rainy",
        "85, Snowy",
        "95, Thunderstorm",
        "100, Unknown"
    })
    void testWeatherConditions(int code, String expectedCondition)
            throws Exception {

        WeatherService service = new WeatherService();

        String json = """
                {
                    "current": {
                        "temperature_2m": 28.5,
                        "relative_humidity_2m": 65,
                        "weather_code": %d,
                        "wind_speed_10m": 12.5
                    }
                }
                """.formatted(code);

        WeatherData weather = service.parseWeather(json);

        assertEquals(expectedCondition, weather.getCondition());
    }
}