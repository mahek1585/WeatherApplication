# Weather Application

A desktop-based Weather Application built using Java and JavaFX. It allows users to search for any city and view its current weather information using the Open-Meteo API.

## Features

- Search weather by city name.
- Display current temperature.
- Show weather conditions with icons.
- Display humidity and wind speed.
- Dynamic background based on weather conditions.
- Handle empty and invalid city searches.
- Handle API request errors.
- Responsive background API calls using JavaFX Task.

## Technologies Used

- Java 27
- JavaFX
- Maven
- Open-Meteo REST API
- Jackson (JSON Parsing)
- JUnit 5

## Project Structure

```text
src/
├── main/
│   ├── java/com/weather/
│   │   ├── model/
│   │   ├── service/
│   │   └── view/
│   └── resources/
│       └── styles.css
└── test/
    └── java/com/weather/
```

## How to Run

1. Clone the repository:

```bash
git clone https://github.com/mahek1585/WeatherApplication.git
```

2. Open the project folder.

3. Run the application:

```bash
mvn clean javafx:run
```

## Run Tests

```bash
mvn clean test
```

## API Used

[Open-Meteo API](https://open-meteo.com/)

- Geocoding API – Finds city coordinates.
- Forecast API – Retrieves current weather information.

## Author

Mahek Shaikh

GitHub: https://github.com/mahek1585