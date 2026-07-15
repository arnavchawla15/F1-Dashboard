package com.apexanalytics.f1dashboard.service;

import com.apexanalytics.f1dashboard.model.Driver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class StrategyEngine {
    private static final Logger logger = LoggerFactory.getLogger(StrategyEngine.class);

    // Tire degradation curves (laps before critical wear)
    private static final int SOFT_TIRE_LIFESPAN = 25;
    private static final int MEDIUM_TIRE_LIFESPAN = 35;
    private static final int HARD_TIRE_LIFESPAN = 50;

    public StrategyEngine() {}

    /**
     * Calculate the recommended pit window for a driver based on tire degradation
     */
    public int calculateRecommendedPitLap(int currentLap, String currentTireCompound, int tireAge) {
        int lifespan = getTireLifespan(currentTireCompound);
        int criticallWear = (int) (lifespan * 0.85); // Pit before 85% wear
        
        int lapsUntilCritical = criticallWear - tireAge;
        int recommendedPitLap = currentLap + lapsUntilCritical;
        
        logger.info("Recommended pit for {} compound at lap {}", currentTireCompound, recommendedPitLap);
        return recommendedPitLap;
    }

    /**
     * Suggest the best tire compound for the next stint
     */
    public String suggestNextCompound(String currentCompound, int remainingLaps) {
        // Simple strategy: alternate compounds strategically
        if (remainingLaps > 40) {
            return "Hard";
        } else if (remainingLaps > 20) {
            return "Medium";
        } else {
            return "Soft";
        }
    }

    /**
     * Calculate time gained by pitting now vs. continuing
     */
    public double calculatePitGain(Driver driver, int currentLap, int remainingLaps) {
        // Estimation: -0.5 seconds per lap due to tire wear
        // +20 seconds for pit stop
        // -0.2 seconds per lap with fresh tires
        
        double wearPenalty = (driver.getTireAge() * 0.05); // Penalty increases with tire age
        double pitstopCost = 20.0; // Approximate pit stop duration in seconds
        double newTireAdvantage = remainingLaps * 0.2; // Fresh tire advantage
        
        return pitstopCost - newTireAdvantage + wearPenalty;
    }

    private int getTireLifespan(String compound) {
        return switch (compound) {
            case "Soft" -> SOFT_TIRE_LIFESPAN;
            case "Medium" -> MEDIUM_TIRE_LIFESPAN;
            case "Hard" -> HARD_TIRE_LIFESPAN;
            default -> 30;
        };
    }

    /**
     * Generate strategy recommendation message
     */
    public String getStrategyRecommendation(Driver driver, int currentLap, int totalLaps) {
        int tireAge = driver.getTireAge();
        String compound = driver.getTireCompound();
        int lifespan = getTireLifespan(compound);
        
        if (tireAge > lifespan * 0.9) {
            return "🔴 CRITICAL: Pit NOW - Tire degradation critical";
        } else if (tireAge > lifespan * 0.7) {
            return "🟡 WARNING: Plan pit stop within 5 laps";
        } else if (tireAge > lifespan * 0.5) {
            return "🟢 OPTIMAL: Pit within next 10 laps";
        } else {
            return "✓ STABLE: Tire performance excellent";
        }
    }
}
