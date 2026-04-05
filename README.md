# My Weather App

## Overview
My Weather App is a simple Java application that allows users to retrieve and display weather information for a specified city. The app interacts with the Open-Meteo API to fetch real-time weather data and presents it in a user-friendly format.

## Features
- User input for city name
- Fetches current weather data from Open-Meteo API
- Displays temperature, humidity, and weather conditions
- Shows 5-day weather forecast with max/min temperatures
- User-friendly output formatting
- City image display

## Project Structure
```
my-weather-app
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── example
│   │   │           └── weather
│   │   │               ├── App.java
│   │   │               ├── WeatherClient.java
│   │   │               ├── WeatherData.java
│   │   │               └── WeatherFormatter.java
│   │   └── resources
│   │       └── config.properties
├── .gitignore
├── pom.xml
└── README.md
```

## Setup Instructions
1. Clone the repository:
   ```
   git clone <repository-url>
   ```
2. Navigate to the project directory:
   ```
   cd my-weather-app
   ```
3. Build the project using Maven:
   ```
   mvn clean install
   ```
4. Run the application:
   ```
   mvn exec:java -Dexec.mainClass="com.example.weather.App"
   ```

### Run in Windows Command Prompt
If `mvn` is not on your PATH, use the full Maven executable path in Command Prompt:

```bat
cd c:\Users\ivanl\App_Meteo\my-weather-app
"C:\Users\ivanl\.maven\maven-3.9.14\bin\mvn" clean compile exec:java -Dexec.mainClass=com.example.weather.App
```

If Maven is on your PATH, you can also use:

```bat
cd c:\Users\ivanl\App_Meteo\my-weather-app
mvn clean compile exec:java -Dexec.mainClass=com.example.weather.App
```

## Usage
- Upon running the application, you will be prompted to enter the name of a city.
- The app will fetch the current weather data and 5-day forecast for the specified city and display it in a readable format.

## Configuration
- The API endpoint and any necessary API keys can be configured in the `src/main/resources/config.properties` file.

## License
This project is licensed under the MIT License. See the LICENSE file for more details.