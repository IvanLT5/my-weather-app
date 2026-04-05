package com.example.weather;

import java.util.List;

public class WeatherFormatter {

    public String formatTemperature(double temperature) {
        return String.format("%.1f °C", temperature);
    }

    public String formatHumidity(double humidity) {
        return String.format("%.1f%%", humidity);
    }

    public String formatConditions(String conditions) {
        try {
            int code = Integer.parseInt(conditions);
            return getItalianWeatherDescription(code);
        } catch (NumberFormatException e) {
            if (conditions == null || conditions.isEmpty()) {
                return "Condizioni non disponibili";
            }
            return conditions.substring(0, 1).toUpperCase() + conditions.substring(1).toLowerCase();
        }
    }

    private String getItalianWeatherDescription(int code) {
        switch (code) {
            case 0:
                return "Cielo sereno";
            case 1:
            case 2:
                return "Cielo poco nuvoloso";
            case 3:
                return "Cielo variabile";
            case 45:
            case 48:
                return "Nebbia";
            case 51:
            case 53:
            case 55:
                return "Pioggia leggera";
            case 56:
            case 57:
                return "Pioggia gelata leggera";
            case 61:
            case 63:
            case 65:
                return "Pioggia";
            case 66:
            case 67:
                return "Pioggia gelata";
            case 71:
            case 73:
            case 75:
                return "Neve";
            case 77:
                return "Grandine";
            case 80:
            case 81:
            case 82:
                return "Rovesci di pioggia";
            case 85:
            case 86:
                return "Rovesci di neve";
            case 95:
                return "Temporale";
            case 96:
            case 99:
                return "Temporale con grandine";
            default:
                return "Condizioni non disponibili";
        }
    }

    public String formatWeatherData(WeatherData weatherData) {
        StringBuilder formattedData = new StringBuilder();
        formattedData.append("Temperatura: ").append(formatTemperature(weatherData.getTemperature())).append("\n");
        formattedData.append("Umidità: ").append(formatHumidity(weatherData.getHumidity())).append("\n");
        formattedData.append("Condizioni: ").append(formatConditions(weatherData.getConditions())).append("\n");
        return formattedData.toString();
    }

    public String formatForecast(List<WeatherData> forecast) {
        StringBuilder formattedData = new StringBuilder();
        formattedData.append("Previsione 5 giorni:\n");
        for (WeatherData wd : forecast) {
            formattedData.append(wd.getDate()).append(": Max ").append(formatTemperature(wd.getTemperature()))
                         .append(", Min ").append(formatTemperature(wd.getMinTemperature()))
                         .append(", ").append(formatConditions(wd.getConditions())).append("\n");
        }
        return formattedData.toString();
    }
}