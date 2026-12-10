package com.weather.view;

import com.weather.model.CityLocation;
import com.weather.model.WeatherData;
import com.weather.service.WeatherService;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;

public class WeatherApp extends Application {

    @Override
    public void start(Stage stage) {

        WeatherService weatherService = new WeatherService();

        // Heading
        Label heading = new Label("Weather Aplication");

        // City Input
        TextField cityInput = new TextField();
        cityInput.setPromptText("Enter City Name");

        // Search BUtton
        Button searchbutton = new Button("Search");

        searchbutton.setOnAction(event -> {

            String city = cityInput.getText().trim();

            if(city.isEmpty()){
                System.out.println("Please Enter a City Name");
                return;
            }
            try{
                // Step 1 : Search City
                String cityResponse = weatherService.searchCity( city);
                // Step 2: Get city coordinates
                CityLocation location =
                        weatherService.parseCityLocation(cityResponse);

                if (location == null) {
                    System.out.println("City not found!");
                    return;
                }

                // Step 3: Fetch weather
                String weatherResponse = weatherService.getWeather(
                        location.getLatitude(),
                        location.getLongitude()
                );

                // Step 4: Parse weather data
                WeatherData weather =
                        weatherService.parseWeather(weatherResponse);

                // Step 5: Display result in terminal
                System.out.println("City: " + location.getCity());
                System.out.println("Temperature: " + weather.getTemperature());
                System.out.println("Condition: " + weather.getCondition());
                System.out.println("Humidity: " + weather.getHumidity());
                System.out.println("Wind Speed: " + weather.getWindSpeed());

            } catch (Exception e) {
                System.out.println("Unable to fetch weather data.");
                System.out.println("Error: " + e.getMessage());
            }
        });

        //Main Layout
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        root.getChildren().addAll(heading, cityInput, searchbutton);

        //Scene
        Scene scene = new Scene(root,500,350);

        stage.setTitle("Weather Application");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}