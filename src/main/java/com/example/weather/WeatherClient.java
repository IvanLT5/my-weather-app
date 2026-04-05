package com.example.weather;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class WeatherClient {
    private static final String API_URL = "https://api.open-meteo.com/v1/forecast";

    public WeatherData getWeatherData(String city) throws Exception {
        double[] coords = geocodeCity(city);
        if (coords == null) {
            return null;
        }
        String urlString = String.format(Locale.US, "%s?latitude=%.4f&longitude=%.4f&current_weather=true", API_URL, coords[0], coords[1]);
        System.out.println("Weather URL: " + urlString);
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        int responseCode = connection.getResponseCode();
        System.out.println("Weather response code: " + responseCode);
        if (responseCode != 200) {
            throw new RuntimeException("Failed : HTTP error code : " + responseCode);
        }

        BufferedReader br = new BufferedReader(new InputStreamReader((connection.getInputStream())));
        StringBuilder response = new StringBuilder();
        String output;
        while ((output = br.readLine()) != null) {
            response.append(output);
        }
        connection.disconnect();

        return parseWeatherData(response.toString());
    }

    public List<WeatherData> getForecastData(String city) throws Exception {
        double[] coords = geocodeCity(city);
        if (coords == null) {
            return null;
        }
        String urlString = String.format(Locale.US, "%s?latitude=%.4f&longitude=%.4f&daily=temperature_2m_max,temperature_2m_min,weathercode&forecast_days=5&timezone=auto", API_URL, coords[0], coords[1]);
        System.out.println("Forecast URL: " + urlString);
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        int responseCode = connection.getResponseCode();
        System.out.println("Forecast response code: " + responseCode);
        if (responseCode != 200) {
            throw new RuntimeException("Failed : HTTP error code : " + responseCode);
        }

        BufferedReader br = new BufferedReader(new InputStreamReader((connection.getInputStream())));
        StringBuilder response = new StringBuilder();
        String output;
        while ((output = br.readLine()) != null) {
            response.append(output);
        }
        connection.disconnect();

        return parseForecastData(response.toString());
    }

    private double[] geocodeCity(String city) throws Exception {
        String geocodeUrl = "https://nominatim.openstreetmap.org/search?format=json&q=" + city.replace(" ", "+");
        System.out.println("Geocoding URL: " + geocodeUrl);
        URL url = new URL(geocodeUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "WeatherApp/1.0");

        int responseCode = connection.getResponseCode();
        System.out.println("Geocode response code: " + responseCode);
        if (responseCode != 200) {
            return null;
        }

        BufferedReader br = new BufferedReader(new InputStreamReader((connection.getInputStream())));
        StringBuilder response = new StringBuilder();
        String output;
        while ((output = br.readLine()) != null) {
            response.append(output);
        }
        connection.disconnect();

        // Parse JSON
        JSONArray results = new JSONArray(response.toString());
        if (results.length() > 0) {
            JSONObject first = results.getJSONObject(0);
            double lat = first.getDouble("lat");
            double lon = first.getDouble("lon");
            return new double[]{lat, lon};
        }
        return null;
    }

    private WeatherData parseWeatherData(String jsonResponse) {
        JSONObject jsonObject = new JSONObject(jsonResponse);
        JSONObject currentWeather = jsonObject.getJSONObject("current_weather");

        WeatherData weatherData = new WeatherData();
        weatherData.setTemperature(currentWeather.getDouble("temperature"));
        weatherData.setHumidity(0.0); // API doesn't provide humidity
        weatherData.setConditions(String.valueOf(currentWeather.getInt("weathercode")));

        return weatherData;
    }

    private List<WeatherData> parseForecastData(String jsonResponse) {
        JSONObject jsonObject = new JSONObject(jsonResponse);
        JSONObject daily = jsonObject.getJSONObject("daily");

        JSONArray dates = daily.getJSONArray("time");
        JSONArray tempMax = daily.getJSONArray("temperature_2m_max");
        JSONArray tempMin = daily.getJSONArray("temperature_2m_min");
        JSONArray weathercodes = daily.getJSONArray("weathercode");

        List<WeatherData> forecast = new ArrayList<>();
        for (int i = 0; i < dates.length(); i++) {
            WeatherData wd = new WeatherData();
            wd.setDate(dates.getString(i));
            wd.setTemperature(tempMax.getDouble(i));
            wd.setMinTemperature(tempMin.getDouble(i));
            wd.setConditions(String.valueOf(weathercodes.getInt(i)));
            forecast.add(wd);
        }
        return forecast;
    }

    public String getCityImageUrl(String city) throws Exception {
        String title = findWikipediaPageTitle(city);
        if (title != null) {
            String thumbnail = findWikipediaThumbnail(title);
            if (thumbnail != null) {
                return thumbnail;
            }
        }
        return getUnsplashImageUrl(city);
    }

    private String findWikipediaPageTitle(String city) throws Exception {
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.toString());
        String searchUrl = "https://en.wikipedia.org/w/api.php?action=query&list=search&format=json&srsearch=" + encodedCity + "&utf8=1";
        URL url = new URL(searchUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "WeatherApp/1.0");

        if (connection.getResponseCode() != 200) {
            return null;
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder response = new StringBuilder();
        String output;
        while ((output = br.readLine()) != null) {
            response.append(output);
        }
        connection.disconnect();

        JSONObject jsonObject = new JSONObject(response.toString());
        JSONObject query = jsonObject.optJSONObject("query");
        if (query == null || !query.has("search")) {
            return null;
        }
        JSONArray search = query.getJSONArray("search");
        if (search.length() == 0) {
            return null;
        }
        return search.getJSONObject(0).getString("title");
    }

    private String findWikipediaThumbnail(String title) throws Exception {
        String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8.toString());
        String wikiUrl = "https://en.wikipedia.org/w/api.php?action=query&format=json&prop=pageimages&piprop=thumbnail&pithumbsize=420&titles=" + encodedTitle;
        URL url = new URL(wikiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "WeatherApp/1.0");

        if (connection.getResponseCode() != 200) {
            return null;
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder response = new StringBuilder();
        String output;
        while ((output = br.readLine()) != null) {
            response.append(output);
        }
        connection.disconnect();

        JSONObject jsonObject = new JSONObject(response.toString());
        JSONObject pages = jsonObject.getJSONObject("query").getJSONObject("pages");
        for (String key : pages.keySet()) {
            JSONObject page = pages.getJSONObject(key);
            if (page.has("thumbnail")) {
                return page.getJSONObject("thumbnail").getString("source");
            }
        }
        return null;
    }

    private String getUnsplashImageUrl(String city) {
        try {
            String query = URLEncoder.encode(city + " skyline", StandardCharsets.UTF_8.toString());
            return "https://source.unsplash.com/420x160/?" + query;
        } catch (Exception e) {
            return null;
        }
    }
}