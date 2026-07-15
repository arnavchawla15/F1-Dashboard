package com.apexanalytics.f1dashboard.model;

public class RaceSession {
    private String raceId;
    private String raceName;
    private String location;
    private double circuitLength;
    private int lapCount;
    private String year;
    private String thumbnailPath;
    private String sessionStatus;
    private String weather;
    private double temperature;

    public RaceSession() {}

    public RaceSession(String raceId, String raceName, String location, double circuitLength, int lapCount) {
        this.raceId = raceId;
        this.raceName = raceName;
        this.location = location;
        this.circuitLength = circuitLength;
        this.lapCount = lapCount;
    }

    // Getters and Setters
    public String getRaceId() { return raceId; }
    public void setRaceId(String raceId) { this.raceId = raceId; }

    public String getRaceName() { return raceName; }
    public void setRaceName(String raceName) { this.raceName = raceName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public double getCircuitLength() { return circuitLength; }
    public void setCircuitLength(double circuitLength) { this.circuitLength = circuitLength; }

    public int getLapCount() { return lapCount; }
    public void setLapCount(int lapCount) { this.lapCount = lapCount; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getThumbnailPath() { return thumbnailPath; }
    public void setThumbnailPath(String thumbnailPath) { this.thumbnailPath = thumbnailPath; }

    public String getSessionStatus() { return sessionStatus; }
    public void setSessionStatus(String sessionStatus) { this.sessionStatus = sessionStatus; }

    public String getWeather() { return weather; }
    public void setWeather(String weather) { this.weather = weather; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    @Override
    public String toString() {
        return String.format("%s - %s (%.2f km, %d laps)", raceName, location, circuitLength, lapCount);
    }
}
