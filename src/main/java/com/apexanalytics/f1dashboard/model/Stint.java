package com.apexanalytics.f1dashboard.model;

public class Stint {
    private String driverId;
    private int lapStart;
    private int lapEnd;
    private String tireCompound;
    private int tireAge;
    private String pitReason;
    private long pitDuration;

    public Stint() {}

    public Stint(String driverId, int lapStart, String tireCompound) {
        this.driverId = driverId;
        this.lapStart = lapStart;
        this.tireCompound = tireCompound;
    }

    // Getters and Setters
    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public int getLapStart() { return lapStart; }
    public void setLapStart(int lapStart) { this.lapStart = lapStart; }

    public int getLapEnd() { return lapEnd; }
    public void setLapEnd(int lapEnd) { this.lapEnd = lapEnd; }

    public String getTireCompound() { return tireCompound; }
    public void setTireCompound(String tireCompound) { this.tireCompound = tireCompound; }

    public int getTireAge() { return tireAge; }
    public void setTireAge(int tireAge) { this.tireAge = tireAge; }

    public String getPitReason() { return pitReason; }
    public void setPitReason(String pitReason) { this.pitReason = pitReason; }

    public long getPitDuration() { return pitDuration; }
    public void setPitDuration(long pitDuration) { this.pitDuration = pitDuration; }
}
