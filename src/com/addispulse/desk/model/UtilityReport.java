package com.addispulse.desk.model;

import com.addispulse.desk.exceptions.InvalidReportException;

/**
 * Civic report for public utility outages or faults (e.g., Water, Electricity, Telecom).
 */
public class UtilityReport extends ServiceReport {

    private String utilityKind;

    public UtilityReport(String id, String title, String location, String utilityKind)
            throws InvalidReportException {
        super(id, title, location);
        setUtilityKind(utilityKind);
    }

    public String getUtilityKind() {
        return utilityKind;
    }

    public void setUtilityKind(String utilityKind) throws InvalidReportException {
        this.utilityKind = requireNonBlank("utilityKind", utilityKind);
    }

    @Override
    public String getCategory() {
        return "Utility";
    }

    @Override
    public int severityScore() {
        String normalized = utilityKind.toLowerCase();
        return switch (normalized) {
            case "water" -> 75;
            case "electricity" -> 80;
            case "telecom" -> 50;
            default -> 60;
        };
    }

    @Override
    public int estimateResolutionHours() {
        String normalized = utilityKind.toLowerCase();
        return switch (normalized) {
            case "water" -> 12;
            case "electricity" -> 8;
            case "telecom" -> 16;
            default -> 14;
        };
    }

    @Override
    protected String formatCategorySpecificDetails() {
        return "Utility Kind    : " + utilityKind;
    }
}
