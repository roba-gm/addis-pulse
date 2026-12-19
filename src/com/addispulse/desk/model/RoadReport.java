package com.addispulse.desk.model;

import com.addispulse.desk.exceptions.InvalidReportException;

/**
 * Civic report for road surface damage such as potholes and cracked asphalt.
 */
public class RoadReport extends ServiceReport {

    private int potholeCount;

    public RoadReport(String id, String title, String location, int potholeCount)
            throws InvalidReportException {
        super(id, title, location);
        setPotholeCount(potholeCount);
    }

    public int getPotholeCount() {
        return potholeCount;
    }

    public void setPotholeCount(int potholeCount) throws InvalidReportException {
        this.potholeCount = requireNonNegative("potholeCount", potholeCount);
    }

    @Override
    public String getCategory() {
        return "Road";
    }

    @Override
    public int severityScore() {
        return Math.min(100, 20 + (potholeCount * 8));
    }

    @Override
    public int estimateResolutionHours() {
        return Math.max(4, 6 + (potholeCount * 2));
    }

    @Override
    protected String formatCategorySpecificDetails() {
        return "Pothole Count   : " + potholeCount;
    }
}
