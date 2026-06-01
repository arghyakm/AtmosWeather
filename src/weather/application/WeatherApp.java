package weather.application;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Scanner;
import java.util.TimeZone;
import javax.imageio.ImageIO;

public class WeatherApp extends JFrame implements ActionListener {

    JTextField searchField;
    JButton searchButton;
    JButton toggleUnitButton;

    // --- STATE VARIABLES ---
    boolean isMetric = true;
    double currentTempC = 0.0;
    double currentWindKmh = 0.0;
    double[] forecastTempsC = new double[4];

    // --- UI ELEMENTS ---
    ArrayList<String> recentSearches = new ArrayList<>();
    JPanel historyPanel;
    JButton[] historyButtons = new JButton[3];

    JLabel temperatureText;
    JLabel weatherConditionDesc;
    JLabel humidityText;
    JLabel windspeedText;
    JLabel weatherIcon;
    JLabel sunriseText;
    JLabel sunsetText;

    // --- FORECAST UI ---
    JPanel forecastContainer;
    JLabel[] forecastDayLabels = new JLabel[4];
    JLabel[] forecastIconLabels = new JLabel[4];
    JLabel[] forecastTempLabels = new JLabel[4];

    public WeatherApp() {
        setTitle("Atmos Weather - Ultimate Edition");

        // --- CUSTOM APP ICON (FIXED WITH ImageIO) ---
        try {
            URL appIconUrl = new URL("https://openweathermap.org/img/wn/02d@2x.png");
            Image appIcon = ImageIO.read(appIconUrl);
            setIconImage(appIcon);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 780);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(25, 25, 25));

        // --- SEARCH BAR AREA ---
        searchField = new JTextField();
        searchField.setBounds(20, 20, 240, 45);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        searchField.setBackground(new Color(45, 45, 45));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        add(searchField);

        searchButton = new JButton("Search");
        searchButton.setBounds(270, 20, 90, 45);
        searchButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchButton.setBackground(new Color(30, 144, 255));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setBorder(BorderFactory.createEmptyBorder());
        searchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchButton.addActionListener(this);
        add(searchButton);

        // --- UNIT TOGGLE BUTTON ---
        toggleUnitButton = new JButton("°C");
        toggleUnitButton.setBounds(370, 20, 45, 45);
        toggleUnitButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        toggleUnitButton.setBackground(new Color(70, 70, 70));
        toggleUnitButton.setForeground(Color.WHITE);
        toggleUnitButton.setFocusPainted(false);
        toggleUnitButton.setBorder(BorderFactory.createEmptyBorder());
        toggleUnitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleUnitButton.addActionListener(this);
        add(toggleUnitButton);

        // --- RECENT SEARCH HISTORY PANEL ---
        historyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        historyPanel.setBounds(20, 75, 400, 35);
        historyPanel.setBackground(new Color(25, 25, 25));

        for (int i = 0; i < 3; i++) {
            historyButtons[i] = new JButton("");
            historyButtons[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            historyButtons[i].setBackground(new Color(50, 50, 50));
            historyButtons[i].setForeground(new Color(200, 200, 200));
            historyButtons[i].setFocusPainted(false);
            historyButtons[i].setVisible(false);
            historyButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            historyButtons[i].addActionListener(e -> {
                JButton clicked = (JButton) e.getSource();
                searchField.setText(clicked.getText());
                fetchWeatherData(clicked.getText());
            });
            historyPanel.add(historyButtons[i]);
        }
        add(historyPanel);

        // --- MAIN WEATHER DISPLAY ---
        weatherIcon = new JLabel();
        weatherIcon.setBounds(175, 110, 100, 100);
        weatherIcon.setHorizontalAlignment(SwingConstants.CENTER);
        add(weatherIcon);

        temperatureText = new JLabel("--°");
        temperatureText.setBounds(0, 210, 450, 60);
        temperatureText.setFont(new Font("Segoe UI", Font.BOLD, 64));
        temperatureText.setForeground(Color.WHITE);
        temperatureText.setHorizontalAlignment(SwingConstants.CENTER);
        add(temperatureText);

        weatherConditionDesc = new JLabel("Enter a city to start");
        weatherConditionDesc.setBounds(0, 280, 450, 30);
        weatherConditionDesc.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        weatherConditionDesc.setForeground(new Color(200, 200, 200));
        weatherConditionDesc.setHorizontalAlignment(SwingConstants.CENTER);
        add(weatherConditionDesc);

        humidityText = new JLabel("Humidity: --%");
        humidityText.setBounds(50, 380, 150, 30);
        humidityText.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        humidityText.setForeground(Color.WHITE);
        add(humidityText);

        windspeedText = new JLabel("Wind: --");
        windspeedText.setBounds(250, 380, 150, 30);
        windspeedText.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        windspeedText.setForeground(Color.WHITE);
        add(windspeedText);

        sunriseText = new JLabel("Sunrise: --:--");
        sunriseText.setBounds(50, 440, 150, 30);
        sunriseText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sunriseText.setForeground(new Color(255, 215, 0));
        add(sunriseText);

        sunsetText = new JLabel("Sunset: --:--");
        sunsetText.setBounds(250, 440, 150, 30);
        sunsetText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sunsetText.setForeground(new Color(255, 140, 0));
        add(sunsetText);

        // --- 4-DAY FORECAST PANEL ---
        forecastContainer = new JPanel(new GridLayout(1, 4, 10, 0));
        forecastContainer.setBounds(20, 520, 400, 180);
        forecastContainer.setBackground(new Color(25, 25, 25));

        for (int i = 0; i < 4; i++) {
            JPanel dayCard = new JPanel(new GridLayout(3, 1));
            dayCard.setBackground(new Color(75, 90, 110));
            dayCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            forecastDayLabels[i] = new JLabel("--");
            forecastDayLabels[i].setForeground(Color.WHITE);
            forecastDayLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
            forecastDayLabels[i].setFont(new Font("Segoe UI", Font.BOLD, 14));

            forecastIconLabels[i] = new JLabel();
            forecastIconLabels[i].setHorizontalAlignment(SwingConstants.CENTER);

            forecastTempLabels[i] = new JLabel("--°");
            forecastTempLabels[i].setForeground(Color.WHITE);
            forecastTempLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
            forecastTempLabels[i].setFont(new Font("Segoe UI", Font.PLAIN, 16));

            dayCard.add(forecastDayLabels[i]);
            dayCard.add(forecastIconLabels[i]);
            dayCard.add(forecastTempLabels[i]);
            forecastContainer.add(dayCard);
        }
        add(forecastContainer);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton) {
            String userInput = searchField.getText().trim();
            if(!userInput.isEmpty()) fetchWeatherData(userInput);
        } else if (e.getSource() == toggleUnitButton) {
            isMetric = !isMetric;
            toggleUnitButton.setText(isMetric ? "°C" : "°F");
            updateWeatherUI();
        }
    }

    private void fetchWeatherData(String city) {
        try {
            // !!! PASTE YOUR ACTUAL API KEY HERE !!!
            String apiKey = "deb37af3d95df79ac5a99e95aed40f7a";
            String formattedCity = city.replaceAll(" ", "+");

            // 1. Fetch Current Weather
            String currentUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + formattedCity + "&appid=" + apiKey + "&units=metric";
            JSONObject currentData = fetchJsonFromApi(currentUrl);

            if (currentData != null) {
                updateCurrentWeather(currentData);

                // 2. Fetch Forecast Data immediately after
                String forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?q=" + formattedCity + "&appid=" + apiKey + "&units=metric";
                JSONObject forecastData = fetchJsonFromApi(forecastUrl);
                if (forecastData != null) updateForecast(forecastData);
            } else {
                weatherConditionDesc.setText("City not found!");
                weatherIcon.setIcon(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- HELPER: API CONNECTION ---
    private JSONObject fetchJsonFromApi(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() == 200) {
                Scanner scanner = new Scanner(url.openStream());
                StringBuilder resultJson = new StringBuilder();
                while (scanner.hasNext()) resultJson.append(scanner.nextLine());
                scanner.close();
                return (JSONObject) new JSONParser().parse(resultJson.toString());
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // --- UPDATE CURRENT WEATHER UI ---
    private void updateCurrentWeather(JSONObject data) {
        try {
            JSONObject mainData = (JSONObject) data.get("main");
            currentTempC = ((Number) mainData.get("temp")).doubleValue();
            long humidity = (long) mainData.get("humidity");

            JSONObject windData = (JSONObject) data.get("wind");
            currentWindKmh = ((Number) windData.get("speed")).doubleValue() * 3.6;

            JSONArray weatherArray = (JSONArray) data.get("weather");
            JSONObject weatherData = (JSONObject) weatherArray.get(0);
            String conditionDesc = (String) weatherData.get("description");
            String mainCondition = (String) weatherData.get("main");

            // Current Weather Icon (We leave this alone so it shows night icons if it's currently night)
            String iconCode = (String) weatherData.get("icon");

            conditionDesc = conditionDesc.substring(0, 1).toUpperCase() + conditionDesc.substring(1);
            String actualCityName = (String) data.get("name");

            // Sunrise & Sunset Math
            JSONObject sysData = (JSONObject) data.get("sys");
            long sunriseUnix = (long) sysData.get("sunrise");
            long sunsetUnix = (long) sysData.get("sunset");
            long timezoneOffset = (long) data.get("timezone");

            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            String sunriseTime = sdf.format(new Date((sunriseUnix + timezoneOffset) * 1000));
            String sunsetTime = sdf.format(new Date((sunsetUnix + timezoneOffset) * 1000));

            // Update Text
            updateHistory(actualCityName);
            updateWeatherUI();
            weatherConditionDesc.setText(conditionDesc);
            humidityText.setText("Humidity: " + humidity + "%");
            sunriseText.setText("Sunrise: " + sunriseTime);
            sunsetText.setText("Sunset: " + sunsetTime);

            // Icon & Vibe Shift
            Image currentImg = ImageIO.read(new URL("https://openweathermap.org/img/wn/" + iconCode + "@2x.png"));
            weatherIcon.setIcon(new ImageIcon(currentImg));

            Color bg;
            switch(mainCondition) {
                case "Clear": bg = new Color(20, 35, 60); break;
                case "Rain": case "Drizzle": case "Thunderstorm": bg = new Color(40, 50, 60); break;
                case "Clouds": bg = new Color(45, 55, 75); break;
                case "Snow": bg = new Color(80, 90, 100); break;
                default: bg = new Color(25, 25, 25); break;
            }
            getContentPane().setBackground(bg);
            historyPanel.setBackground(bg);
            forecastContainer.setBackground(bg);
            getContentPane().repaint();

        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- FEATURE: 4-DAY FORECAST ALGORITHM (THE ICON VISIBILITY FIX) ---
    private void updateForecast(JSONObject forecastData) {
        try {
            JSONArray list = (JSONArray) forecastData.get("list");
            SimpleDateFormat inFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat outFormat = new SimpleDateFormat("EEE");

            // The API sends data every 3 hours.
            // Grabbing the 7th, 15th, 23rd, and 31st items jumps ahead roughly 1, 2, 3, and 4 days.
            int[] dailyIndices = {7, 15, 23, 31};

            for (int i = 0; i < 4; i++) {
                if (dailyIndices[i] < list.size()) {
                    JSONObject item = (JSONObject) list.get(dailyIndices[i]);
                    String dtTxt = (String) item.get("dt_txt");

                    JSONObject mainData = (JSONObject) item.get("main");
                    forecastTempsC[i] = ((Number) mainData.get("temp")).doubleValue();

                    JSONArray weatherArray = (JSONArray) item.get("weather");
                    JSONObject weatherData = (JSONObject) weatherArray.get(0);

                    // --- THE FIX IS HERE ---
                    String rawIconCode = (String) weatherData.get("icon");
                    // Force the icon to be the 'Day' version ('d') so it doesn't camouflage into the dark UI
                    String iconCode = rawIconCode.substring(0, 2) + "d";

                    Date date = inFormat.parse(dtTxt);
                    forecastDayLabels[i].setText(outFormat.format(date).toUpperCase());

                    // Using ImageIO to guarantee the image downloads before painting
                    Image img = ImageIO.read(new URL("https://openweathermap.org/img/wn/" + iconCode + ".png"));
                    forecastIconLabels[i].setIcon(new ImageIcon(img));
                }
            }
            updateWeatherUI();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- MATH & UI TOGGLE ---
    private void updateWeatherUI() {
        if (currentTempC == 0.0) return;

        if (isMetric) {
            temperatureText.setText(Math.round(currentTempC) + "°C");
            windspeedText.setText("Wind: " + Math.round(currentWindKmh) + " km/h");
            for(int i = 0; i < 4; i++) {
                if(forecastDayLabels[i].getText().equals("--")) continue;
                forecastTempLabels[i].setText(Math.round(forecastTempsC[i]) + "°C");
            }
        } else {
            temperatureText.setText(Math.round((currentTempC * 9/5) + 32) + "°F");
            windspeedText.setText("Wind: " + Math.round(currentWindKmh / 1.609) + " mph");
            for(int i = 0; i < 4; i++) {
                if(forecastDayLabels[i].getText().equals("--")) continue;
                forecastTempLabels[i].setText(Math.round((forecastTempsC[i] * 9/5) + 32) + "°F");
            }
        }
    }

    // --- SEARCH HISTORY ---
    private void updateHistory(String city) {
        if (recentSearches.contains(city)) recentSearches.remove(city);
        recentSearches.add(0, city);
        if (recentSearches.size() > 3) recentSearches.remove(3);

        for (int i = 0; i < recentSearches.size(); i++) {
            historyButtons[i].setText(recentSearches.get(i));
            historyButtons[i].setVisible(true);
        }
    }

    public static void main(String[] args) {
        new WeatherApp();
    }
}