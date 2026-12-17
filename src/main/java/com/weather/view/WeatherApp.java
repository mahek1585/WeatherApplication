
package com.weather.view;

import com.weather.model.CityLocation;
import com.weather.model.WeatherData;
import com.weather.service.WeatherService;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.concurrent.Task;

public class WeatherApp extends Application {

    @Override
    public void start(Stage stage) {

        WeatherService weatherService = new WeatherService();

        Label heading = new Label("WEATHER DASHBOARD");
        heading.getStyleClass().add("heading");

        Label subtitle = new Label("Check live weather of any city");

        TextField cityInput = new TextField();
        cityInput.setPromptText("Enter city name");
        cityInput.setPrefWidth(300);

        Button searchButton = new Button("Search");

        HBox searchBox = new HBox(12, cityInput, searchButton);
        searchBox.setAlignment(Pos.CENTER);

        Label cityLabel = new Label("Search a city to get started");
        cityLabel.getStyleClass().add("city-name");

        Label temperatureLabel = new Label("--°C");
        temperatureLabel.getStyleClass().add("main-temperature");

        Label conditionLabel = new Label("🌤️ --");
        conditionLabel.getStyleClass().add("main-condition");

        Label humidityLabel = new Label("-- %");
        Label windSpeedLabel = new Label("-- km/h");

        humidityLabel.getStyleClass().add("weather-value");
        windSpeedLabel.getStyleClass().add("weather-value");

        Label feelsLabel = new Label("Live weather information");
        feelsLabel.getStyleClass().add("info-text");

        VBox temperatureCard = createCard("🌡️ TEMPERATURE", temperatureLabel);
        VBox conditionCard = createCard("🌤️ CONDITION", conditionLabel);
        VBox humidityCard = createCard("💧 HUMIDITY", humidityLabel);
        VBox windCard = createCard("💨 WIND SPEED", windSpeedLabel);

        GridPane weatherGrid = new GridPane();
        weatherGrid.setHgap(18);
        weatherGrid.setVgap(18);
        weatherGrid.setAlignment(Pos.CENTER);

        weatherGrid.add(temperatureCard, 0, 0);
        weatherGrid.add(conditionCard, 1, 0);
        weatherGrid.add(humidityCard, 0, 1);
        weatherGrid.add(windCard, 1, 1);

        Label messageLabel = new Label();
        messageLabel.getStyleClass().add("message");

        VBox root = new VBox(
                18,
                heading,
                subtitle,
                searchBox,
                cityLabel,
                feelsLabel,
                weatherGrid,
                messageLabel
        );

        root.setId("weather-root");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(35));

        searchButton.setOnAction(event -> {

            String city = cityInput.getText().trim();
            messageLabel.setText("");

            if (city.isEmpty()) {
                messageLabel.setText("Please enter a city name!");
                return;
            }

            messageLabel.setText("Loading weather...");
            searchButton.setDisable(true);

            Task<WeatherData> weatherTask = new Task<>() {

                @Override
                protected WeatherData call() throws Exception {

                    String cityResponse = weatherService.searchCity(city);

                    CityLocation location =
                            weatherService.parseCityLocation(cityResponse);

                    if (location == null) {
                        return null;
                    }

                    String weatherResponse = weatherService.getWeather(
                            location.getLatitude(),
                            location.getLongitude()
                    );

                    WeatherData weather =
                            weatherService.parseWeather(weatherResponse);

                    weather.setCity(location.getCity());

                    return weather;
                }
            };

            weatherTask.setOnSucceeded(e -> {

                WeatherData weather = weatherTask.getValue();

                if (weather == null) {
                    messageLabel.setText("City not found! Please try again.");
                    searchButton.setDisable(false);
                    return;
                }

                String condition = weather.getCondition();

                cityLabel.setText("📍 " + weather.getCity());
                temperatureLabel.setText(weather.getTemperature() + " °C");

                if (condition.equals("Clear Sky")) {
                    conditionLabel.setText("☀️ " + condition);
                    root.setStyle("-fx-background-color: linear-gradient(to bottom right, #fef3c7, #bae6fd);");
                } else if (condition.equals("Cloudy")) {
                    conditionLabel.setText("☁️ " + condition);
                    root.setStyle("-fx-background-color: linear-gradient(to bottom right, #cbd5e1, #e0f2fe);");
                } else if (condition.equals("Foggy")) {
                    conditionLabel.setText("🌫️ " + condition);
                    root.setStyle("-fx-background-color: linear-gradient(to bottom right, #e2e8f0, #cbd5e1);");
                } else if (condition.equals("Rainy") || condition.equals("Rain Showers")) {
                    conditionLabel.setText("🌧️ " + condition);
                    root.setStyle("-fx-background-color: linear-gradient(to bottom right, #bfdbfe, #64748b);");
                } else if (condition.equals("Snowy")) {
                    conditionLabel.setText("❄️ " + condition);
                    root.setStyle("-fx-background-color: linear-gradient(to bottom right, #f0f9ff, #bae6fd);");
                } else if (condition.equals("Thunderstorm")) {
                    conditionLabel.setText("⛈️ " + condition);
                    root.setStyle("-fx-background-color: linear-gradient(to bottom right, #94a3b8, #475569);");
                } else {
                    conditionLabel.setText("🌤️ " + condition);
                }

                humidityLabel.setText(weather.getHumidity() + " %");
                windSpeedLabel.setText(weather.getWindSpeed() + " km/h");

                feelsLabel.setText("Current weather conditions");
                messageLabel.setText("");

                searchButton.setDisable(false);
            });

            weatherTask.setOnFailed(e -> {
                Throwable exception = weatherTask.getException();

                if (exception != null) {
                    exception.printStackTrace();
                }

                messageLabel.setText(
                        "Unable to fetch weather data. Please try again."
                );

                searchButton.setDisable(false);
            });

            Thread thread = new Thread(weatherTask);
            thread.setDaemon(true);
            thread.start();
        });

        Scene scene = new Scene(root, 750, 650);

        scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm()
        );

        stage.setTitle("Weather Dashboard");
        stage.setScene(scene);
        stage.setMinWidth(700);
        stage.setMinHeight(600);
        stage.show();
    }

    private VBox createCard(String title, Label value) {

        Label cardTitle = new Label(title);
        cardTitle.getStyleClass().add("card-title");

        VBox card = new VBox(15, cardTitle, value);
        card.getStyleClass().add("weather-card");
        card.setAlignment(Pos.CENTER);

        return card;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
