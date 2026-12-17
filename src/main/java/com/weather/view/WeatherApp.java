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
import javafx.scene.layout.GridPane;
import javafx.concurrent.Task;

public class WeatherApp extends Application {

    @Override
    public void start(Stage stage) {

        WeatherService weatherService = new WeatherService();

        
        // Weather Information Labels
        Label cityLabel = new Label("City: ");
        Label messageLabel = new Label();
        Label temperatureLabel = new Label("-- °C");
        Label conditionLabel = new Label("🌤️ --");
        Label humidityLabel = new Label("-- %");
        Label windSpeedLabel = new Label("-- km/h");

        temperatureLabel.getStyleClass().add("weather-value");
        conditionLabel.getStyleClass().add("weather-value");
        humidityLabel.getStyleClass().add("weather-value");
        windSpeedLabel.getStyleClass().add("weather-value");

        // Weather Cards Layout
        GridPane weatherGrid = new GridPane();

        weatherGrid.setHgap(20);
        weatherGrid.setVgap(20);
        weatherGrid.setAlignment(Pos.CENTER);

        // Weather Cards
        VBox temperatureCard = new VBox(8, new Label("Temperature :"), temperatureLabel);
        VBox conditionCard = new VBox(8, new Label("Condition :"), conditionLabel);
        VBox humidityCard = new VBox(8, new Label("Humidity :"), humidityLabel);
        VBox windCard = new VBox(8, new Label("Wind Speed :"), windSpeedLabel);

        // Add Cards to GridPane
        weatherGrid.add(temperatureCard, 0, 0);
        weatherGrid.add(conditionCard, 1, 0);
        weatherGrid.add(humidityCard, 0, 1);
        weatherGrid.add(windCard, 1, 1);

        temperatureCard.getStyleClass().add("weather-card");
        conditionCard.getStyleClass().add("weather-card");
        humidityCard.getStyleClass().add("weather-card");
        windCard.getStyleClass().add("weather-card");
       
        // Heading
        Label heading = new Label("Weather Application");
        heading.getStyleClass().add("heading");

        // City Input
        TextField cityInput = new TextField();
        cityInput.setPromptText("Enter City Name");

          //Main Layout
        VBox root = new VBox(20);

        root.setId("weather-root");

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        // Search BUtton
        Button searchbutton = new Button("Search");

        searchbutton.setOnAction(event -> {

            String city = cityInput.getText().trim();
            messageLabel.setText("");

            if (city.isEmpty()) {
                messageLabel.setText("Please enter a city name!");
                return;
            }
            messageLabel.setText("Loading weather...");
            searchbutton.setDisable(true);

            Task<WeatherData> weatherTask = new Task<>() {

                @Override
                protected WeatherData call() throws Exception {

                    // Step 1: Search City
                    String cityResponse = weatherService.searchCity(city);

                    // Step 2: Get City Coordinates
                    CityLocation location =
                            weatherService.parseCityLocation(cityResponse);

                    if (location == null) {
                        return null;
                    }

                    // Step 3: Fetch Weather
                    String weatherResponse = weatherService.getWeather(
                            location.getLatitude(),
                            location.getLongitude()
                    );

                    // Step 4: Parse Weather Data
                    WeatherData weather =
                            weatherService.parseWeather(weatherResponse);

                    weather.setCity(location.getCity());

                    return weather;
                }
            };

            // Task Success
            weatherTask.setOnSucceeded(e -> {

                WeatherData weather = weatherTask.getValue();

                if (weather == null) {
                    messageLabel.setText("City not found! Please try again.");
                    searchbutton.setDisable(false);
                    return;
                }

                cityLabel.setText("City: " + weather.getCity());
                temperatureLabel.setText(weather.getTemperature() + " °C");
                String condition = weather.getCondition();

                if (condition.equals("Clear Sky")) {
                    conditionLabel.setText("☀️ " + condition);
                } else if (condition.equals("Cloudy")) {
                    conditionLabel.setText("☁️ " + condition);
                } else if (condition.equals("Foggy")) {
                    conditionLabel.setText("🌫️ " + condition);
                } else if (condition.equals("Rainy") || condition.equals("Rain Showers")) {
                    conditionLabel.setText("🌧️ " + condition);
                } else if (condition.equals("Snowy")) {
                    conditionLabel.setText("❄️ " + condition);
                } else if (condition.equals("Thunderstorm")) {
                    conditionLabel.setText("⛈️ " + condition);
                } else {
                    conditionLabel.setText("🌤️ " + condition);
                }

               if (condition.equals("Clear Sky")) {
                    root.setStyle("-fx-background-color: #fff7d6;");
                } else if (condition.equals("Cloudy")) {
                    root.setStyle("-fx-background-color: #e2e8f0;");
                } else if (condition.equals("Rainy") || condition.equals("Rain Showers")) {
                    root.setStyle("-fx-background-color: #dbeafe;");
                } else if (condition.equals("Snowy")) {
                    root.setStyle("-fx-background-color: #eff6ff;");
                } else if (condition.equals("Thunderstorm")) {
                    root.setStyle("-fx-background-color: #cbd5e1;");
                } else {
                    root.setStyle("-fx-background-color: #eef4ff;");
                }       
                  humidityLabel.setText(weather.getHumidity() + " %");
                windSpeedLabel.setText(weather.getWindSpeed() + " km/h");

                messageLabel.setText("");
                searchbutton.setDisable(false);
            });

            // Task Failure
            weatherTask.setOnFailed(e -> {
                messageLabel.setText(
                    "Unable to fetch weather data. Please try again."
                );

                searchbutton.setDisable(false);
            });

            // Start Background Thread
            Thread thread = new Thread(weatherTask);
            thread.setDaemon(true);
            thread.start();

        });

      

        root.getChildren().addAll(
            heading,
            cityInput,
            searchbutton,
            cityLabel,
            weatherGrid,
            messageLabel
        );

        //Scene
        Scene scene = new Scene(root,650,550);

        scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm()
        );

        stage.setTitle("Weather Application");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}