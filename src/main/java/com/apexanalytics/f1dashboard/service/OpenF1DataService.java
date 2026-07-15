package com.apexanalytics.f1dashboard.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class OpenF1DataService {
    private static final Logger logger = LoggerFactory.getLogger(OpenF1DataService.class);
    private static final String BASE_URL = "https://api.openf1.org/v1";
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private boolean mockMode = false;

    public OpenF1DataService() {
        // Try to detect if we have internet connectivity
        checkConnectivity();
    }

    private void checkConnectivity() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(BASE_URL + "/drivers?session_key=9158"))
                    .timeout(java.time.Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                logger.warn("API connectivity check failed with status: {}", response.statusCode());
                mockMode = true;
            }
        } catch (Exception e) {
            logger.warn("Unable to connect to OpenF1 API, enabling Mock Mode: {}", e.getMessage());
            mockMode = true;
        }
    }

    public JsonNode fetchSessionData(String sessionKey) {
        if (mockMode) {
            return getMockSessionData(sessionKey);
        }

        try {
            String url = BASE_URL + "/sessions?session_key=" + sessionKey;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(url))
                    .timeout(java.time.Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readTree(response.body());
            } else {
                logger.error("API Error: {}", response.statusCode());
                return getMockSessionData(sessionKey);
            }
        } catch (Exception e) {
            logger.error("Error fetching session data: {}", e.getMessage());
            mockMode = true;
            return getMockSessionData(sessionKey);
        }
    }

    public JsonNode fetchDriversData(String sessionKey) {
        if (mockMode) {
            return getMockDriversData(sessionKey);
        }

        try {
            String url = BASE_URL + "/drivers?session_key=" + sessionKey;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(url))
                    .timeout(java.time.Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readTree(response.body());
            } else {
                logger.error("API Error: {}", response.statusCode());
                return getMockDriversData(sessionKey);
            }
        } catch (Exception e) {
            logger.error("Error fetching drivers data: {}", e.getMessage());
            mockMode = true;
            return getMockDriversData(sessionKey);
        }
    }

    public JsonNode fetchTelemetryData(String sessionKey, String driverId) {
        if (mockMode) {
            return getMockTelemetryData(driverId);
        }

        try {
            String url = BASE_URL + "/car_data?session_key=" + sessionKey + "&driver_number=" + driverId;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(url))
                    .timeout(java.time.Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readTree(response.body());
            } else {
                return getMockTelemetryData(driverId);
            }
        } catch (Exception e) {
            logger.error("Error fetching telemetry data: {}", e.getMessage());
            mockMode = true;
            return getMockTelemetryData(driverId);
        }
    }

    // Mock Data Methods for Offline Mode
    private JsonNode getMockSessionData(String sessionKey) {
        String json = "[]";
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            return null;
        }
    }

    private JsonNode getMockDriversData(String sessionKey) {
        String json = "[" +
                "  {\"driver_number\": 1, \"first_name\": \"Max\", \"last_name\": \"Verstappen\", \"team_name\": \"Red Bull Racing\"}," +
                "  {\"driver_number\": 11, \"first_name\": \"Sergio\", \"last_name\": \"Pérez\", \"team_name\": \"Red Bull Racing\"}," +
                "  {\"driver_number\": 81, \"first_name\": \"Oscar\", \"last_name\": \"Piastri\", \"team_name\": \"McLaren\"}," +
                "  {\"driver_number\": 4, \"first_name\": \"Lando\", \"last_name\": \"Norris\", \"team_name\": \"McLaren\"}," +
                "  {\"driver_number\": 44, \"first_name\": \"Lewis\", \"last_name\": \"Hamilton\", \"team_name\": \"Mercedes\"}," +
                "  {\"driver_number\": 63, \"first_name\": \"George\", \"last_name\": \"Russell\", \"team_name\": \"Mercedes\"}" +
                "]";
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            return null;
        }
    }

    private JsonNode getMockTelemetryData(String driverId) {
        String json = "[" +
                "  {\"speed\": 280, \"rpm\": 12000, \"gear\": 7, \"throttle\": 100, \"brake\": 0}," +
                "  {\"speed\": 250, \"rpm\": 11500, \"gear\": 6, \"throttle\": 85, \"brake\": 15}," +
                "  {\"speed\": 200, \"rpm\": 10000, \"gear\": 5, \"throttle\": 60, \"brake\": 40}" +
                "]";
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isMockMode() {
        return mockMode;
    }

    public void setMockMode(boolean mockMode) {
        this.mockMode = mockMode;
        logger.info("Mock mode set to: {}", mockMode);
    }
}
