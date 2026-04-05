package com.example.weather;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class App {
    public static void main(String[] args) {
        System.out.println("Starting Weather App GUI...");
        SwingUtilities.invokeLater(() -> createAndShowGUI());
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Weather App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // frame.setSize(450, 350); // Removed for responsive design
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(135, 206, 235)); // Sky blue background

        // Titolo
        JLabel titleLabel = new JLabel("🌤️ App Meteo", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        frame.add(titleLabel, BorderLayout.NORTH);

        // Panel for input
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout());
        inputPanel.setBackground(new Color(135, 206, 235));

        JLabel cityLabel = new JLabel("Inserisci il nome della città:");
        cityLabel.setForeground(Color.WHITE);
        cityLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        JTextField cityField = new JTextField(15);
        cityField.setFont(new Font("Arial", Font.PLAIN, 14));
        JButton fetchButton = new JButton("Mostra meteo 🌍");
        fetchButton.setFont(new Font("Arial", Font.BOLD, 14));
        fetchButton.setBackground(new Color(70, 130, 180));
        fetchButton.setForeground(Color.WHITE);

        inputPanel.add(cityLabel);
        inputPanel.add(cityField);
        inputPanel.add(fetchButton);

        // Panel per output
        JPanel outputPanel = new JPanel();
        outputPanel.setLayout(new GridBagLayout());
        outputPanel.setBackground(new Color(135, 206, 235));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;

        JLabel tempLabel = new JLabel("Temperatura: ", JLabel.LEFT);
        tempLabel.setFont(new Font("Arial", Font.BOLD, 18));
        tempLabel.setForeground(Color.WHITE);
        gbc.gridy = 0;
        outputPanel.add(tempLabel, gbc);

        JLabel humidityLabel = new JLabel("Umidità: ", JLabel.LEFT);
        humidityLabel.setFont(new Font("Arial", Font.BOLD, 18));
        humidityLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        outputPanel.add(humidityLabel, gbc);

        JLabel conditionsLabel = new JLabel("Condizioni: ", JLabel.LEFT);
        conditionsLabel.setFont(new Font("Arial", Font.BOLD, 18));
        conditionsLabel.setForeground(Color.WHITE);
        gbc.gridy = 2;
        outputPanel.add(conditionsLabel, gbc);

        JTextArea forecastArea = new JTextArea(5, 30);
        forecastArea.setEditable(false);
        forecastArea.setFont(new Font("Arial", Font.PLAIN, 14));
        forecastArea.setBackground(new Color(135, 206, 235));
        forecastArea.setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(forecastArea);
        scrollPane.setPreferredSize(new Dimension(400, 100));
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        outputPanel.add(scrollPane, gbc);

        JLabel imageLabel = new JLabel("Immagine città", JLabel.CENTER);
        imageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        imageLabel.setForeground(Color.WHITE);
        imageLabel.setPreferredSize(new Dimension(600, 200));
        imageLabel.setHorizontalTextPosition(JLabel.CENTER);
        imageLabel.setVerticalTextPosition(JLabel.CENTER);
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBackground(new Color(135, 206, 235));
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(outputPanel, BorderLayout.CENTER);
        frame.add(imagePanel, BorderLayout.SOUTH);

        // Action listener for button
        fetchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String city = cityField.getText().trim();
                if (!city.isEmpty()) {
                    try {
                        WeatherClient weatherClient = new WeatherClient();
                        WeatherData weatherData = weatherClient.getWeatherData(city);
                        if (weatherData != null) {
                            WeatherFormatter formatter = new WeatherFormatter();
                            tempLabel.setText("Temperatura: " + formatter.formatTemperature(weatherData.getTemperature()));
                            humidityLabel.setText("Umidità: " + formatter.formatHumidity(weatherData.getHumidity()));
                            conditionsLabel.setText("Condizioni: " + formatter.formatConditions(weatherData.getConditions()));

                            List<WeatherData> forecast = weatherClient.getForecastData(city);
                            if (forecast != null) {
                                forecastArea.setText(formatter.formatForecast(forecast));
                            } else {
                                forecastArea.setText("Previsione non disponibile");
                            }

                            String imageUrl = weatherClient.getCityImageUrl(city);
                            if (imageUrl != null) {
                                try {
                                    BufferedImage image = loadImageFromUrl(imageUrl);
                                    if (image != null) {
                                        Image scaledImage = image.getScaledInstance(600, 200, Image.SCALE_SMOOTH);
                                        imageLabel.setIcon(new ImageIcon(scaledImage));
                                        imageLabel.setText("");
                                    } else {
                                        imageLabel.setIcon(null);
                                        imageLabel.setText("Immagine non disponibile");
                                    }
                                } catch (Exception imgEx) {
                                    imageLabel.setIcon(null);
                                    imageLabel.setText("Immagine non disponibile");
                                }
                            } else {
                                imageLabel.setIcon(null);
                                imageLabel.setText("Immagine non disponibile");
                            }
                        } else {
                            JOptionPane.showMessageDialog(frame, "Impossibile recuperare i dati meteo per " + city, "Errore", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, "Errore: " + ex.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(frame, "Inserisci il nome di una città.", "Avviso", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        frame.setMinimumSize(new Dimension(500, 400));
        frame.pack();
        frame.setVisible(true);
    }

    private static BufferedImage loadImageFromUrl(String imageUrl) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(imageUrl).openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "WeatherApp/1.0");
        connection.setInstanceFollowRedirects(true);
        try (InputStream in = connection.getInputStream()) {
            return ImageIO.read(in);
        }
    }
}