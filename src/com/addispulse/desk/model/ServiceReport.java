package com.addispulse.desk.model;

import com.addispulse.desk.contracts.Dispatchable;
import com.addispulse.desk.contracts.Reportable;
import com.addispulse.desk.exceptions.InvalidReportException;
import com.addispulse.desk.exceptions.UnauthorizedTransitionException;

/**
 * Abstract base class representing a civic service report in Addis Ababa.
 */
public abstract class ServiceReport implements Dispatchable, Reportable {

    private String id;
    private String title;
    private String location;
    private ReportStatus status;
    private String assignedWorker;

    protected ServiceReport(String id, String title, String location) throws InvalidReportException {
        setId(id);
        setTitle(title);
        setLocation(location);
        this.status = ReportStatus.OPEN;
        this.assignedWorker = "";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) throws InvalidReportException {
        this.id = requireNonBlank("id", id);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) throws InvalidReportException {
        this.title = requireNonBlank("title", title);
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) throws InvalidReportException {
        this.location = requireNonBlank("location", location);
    }

    public ReportStatus getStatus() {
        return status;
    }

    public String getAssignedWorker() {
        return assignedWorker;
    }

    public void setAssignedWorker(String assignedWorker) throws InvalidReportException {
        this.assignedWorker = requireNonBlank("assignedWorker", assignedWorker);
    }

    @Override
    public void assignWorker(String workerName) {
        if (workerName == null || workerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Assigned worker name must not be null or blank.");
        }
        this.assignedWorker = workerName.trim();
    }

    /**
     * Transitions this report to the next lifecycle state if permitted.
     */
    public void transitionTo(ReportStatus next) throws UnauthorizedTransitionException {
        if (!status.canTransitionTo(next)) {
            throw new UnauthorizedTransitionException(status, next);
        }
        this.status = next;
    }

    /**
     * Returns the domain-specific category label for this report.
     */
    public abstract String getCategory();

    /**
     * Calculates a normalized severity score used for prioritization.
     */
    public abstract int severityScore();

    /**
     * Returns category-specific details formatted for the detail card.
     */
    protected abstract String formatCategorySpecificDetails();

    @Override
    public String[] toSummaryRow() {
        String workerDisplay = (assignedWorker == null || assignedWorker.isBlank())
                ? "Unassigned"
                : assignedWorker;
        return new String[] {
                id,
                getCategory(),
                title,
                location,
                status.name(),
                String.valueOf(severityScore()),
                estimateResolutionHours() + " hrs",
                workerDisplay
        };
    }

    @Override
    public String formatDetailCard() {
        String workerDisplay = (assignedWorker == null || assignedWorker.isBlank())
                ? "Unassigned"
                : assignedWorker;
        return "========================================\n"
                + "Report ID       : " + id + "\n"
                + "Category        : " + getCategory() + "\n"
                + "Title           : " + title + "\n"
                + "Location        : " + location + "\n"
                + "Status          : " + status.name() + "\n"
                + "Severity Score  : " + severityScore() + "\n"
                + "Est. Resolution : " + estimateResolutionHours() + " hours\n"
                + "Assigned Worker : " + workerDisplay + "\n"
                + "----------------------------------------\n"
                + formatCategorySpecificDetails() + "\n"
                + "========================================";
    }

    protected static String requireNonBlank(String fieldName, String value) throws InvalidReportException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidReportException(fieldName, "must not be null or blank.");
        }
        return value.trim();
    }

    protected static int requireNonNegative(String fieldName, int value) throws InvalidReportException {
        if (value < 0) {
            throw new InvalidReportException(fieldName, "must not be negative (received " + value + ").");
        }
        return value;
    }
}
