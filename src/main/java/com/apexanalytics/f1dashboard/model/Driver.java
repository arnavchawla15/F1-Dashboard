package com.apexanalytics.f1dashboard.model;

public class Driver {
    private String driverId;
    private String driverName;
    private String teamName;
    private int position;
    private double currentSpeed;
    private int currentGear;
    private int currentRPM;
    private int tireAge;
    private String tireCompound;
    private double gapToLeader;
    private double lapTime;

    public Driver() {}

    public Driver(String driverId, String driverName, String teamName, int position) {
        this.driverId = driverId;
        this.driverName = driverName;
        this.teamName = teamName;
        this.position = position;
    }

    // Getters and Setters
    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public double getCurrentSpeed() { return currentSpeed; }
    public void setCurrentSpeed(double currentSpeed) { this.currentSpeed = currentSpeed; }

    public int getCurrentGear() { return currentGear; }
    public void setCurrentGear(int currentGear) { this.currentGear = currentGear; }

    public int getCurrentRPM() { return currentRPM; }
    public void setCurrentRPM(int currentRPM) { this.currentRPM = currentRPM; }

    public int getTireAge() { return tireAge; }
    public void setTireAge(int tireAge) { this.tireAge = tireAge; }

    public String getTireCompound() { return tireCompound; }
    public void setTireCompound(String tireCompound) { this.tireCompound = tireCompound; }

    public double getGapToLeader() { return gapToLeader; }
    public void setGapToLeader(double gapToLeader) { this.gapToLeader = gapToLeader; }

    public double getLapTime() { return lapTime; }
    public void setLapTime(double lapTime) { this.lapTime = lapTime; }

    public String getThreeLetterCode() {
        if (driverName == null || driverName.isEmpty()) {
            return "???";
        }
        String[] parts = driverName.split(" ");
        if (parts.length >= 2) {
            // Take first letter of first name + first two letters of last name
            String first = String.valueOf(parts[0].charAt(0)).toUpperCase();
            String last = parts[parts.length - 1].length() >= 2 ? 
                parts[parts.length - 1].substring(0, 2).toUpperCase() : 
                parts[parts.length - 1].toUpperCase();
            return (first + last).length() >= 3 ? (first + last).substring(0, 3) : (first + last);
        }
        return driverName.length() >= 3 ? driverName.substring(0, 3).toUpperCase() : driverName.toUpperCase();
    }

    @Override
    public String toString() {
        return String.format("%d. %s (%s) - Speed: %.1f km/h, Tire: %s", 
            position, driverName, teamName, currentSpeed, tireCompound);
    }
}
