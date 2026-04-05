package com.example.weather;

public class WeatherData {
    private double temperature;
    private double minTemperature;
    private double humidity;
    private String conditions;
    private String date;

    public WeatherData(double temperature, double humidity, String conditions) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.conditions = conditions;
    }

    public WeatherData() {
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getMinTemperature() {
        return minTemperature;
    }

    public void setMinTemperature(double minTemperature) {
        this.minTemperature = minTemperature;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}