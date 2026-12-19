package com.addispulse.desk.model;

import com.addispulse.desk.exceptions.InvalidReportException;

/**
 * Civic report for public safety hazards rated from 1 (low) to 5 (critical).
 */
public class SafetyReport extends ServiceReport {

    private int hazardLevel;

    public SafetyReport(String id, String title, String location, int hazardLevel)
            throws InvalidReportException {
        super(id, title, location);
        setHazardLevel(hazardLevel);
    }

    public int getHazardLevel() {
        return hazardLevel;
    }

    public void setHazardLevel(int hazardLevel) throws InvalidReportException {
        requireNonNegative("hazardLevel", hazardLevel);
        if (hazardLevel < 1 || hazardLevel > 5) {
            throw new InvalidReportException("hazardLevel",
                    "must be between 1 and 5 (received " + hazardLevel + ").");
        }
        this.hazardLevel = hazardLevel;
    }

    @Override
    public String getCategory() {
        return "Safety";
    }

    @Override
    public int severityScore() {
        return hazardLevel * 20;
    }

    @Override
    public int estimateResolutionHours() {
        return switch (hazardLevel) {
            case 5 -> 2;
            case 4 -> 4;
            case 3 -> 6;
            case 2 -> 10;
            default -> 18;
        };
    }

    @Override
    protected String formatCategorySpecificDetails() {
        return "Hazard Level    : " + hazardLevel + " / 5";
    }
}
