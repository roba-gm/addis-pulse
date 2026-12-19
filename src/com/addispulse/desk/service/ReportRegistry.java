package com.addispulse.desk.service;

import com.addispulse.desk.exceptions.DuplicateIdException;
import com.addispulse.desk.exceptions.InvalidReportException;
import com.addispulse.desk.model.ReportStatus;
import com.addispulse.desk.model.ServiceReport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * In-memory registry storing and querying civic service reports.
 */
public class ReportRegistry {

    private final List<ServiceReport> reports = new ArrayList<>();

    /**
     * Registers a new report after checking for null and duplicate IDs.
     */
    public void register(ServiceReport report) throws DuplicateIdException, InvalidReportException {
        if (report == null) {
            throw new InvalidReportException("report", "must not be null.");
        }
        if (findById(report.getId()).isPresent()) {
            throw new DuplicateIdException(report.getId());
        }
        reports.add(report);
    }

    /**
     * Finds a report by ID (case-insensitive trim match).
     */
    public Optional<ServiceReport> findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        String normalized = id.trim();
        for (ServiceReport report : reports) {
            if (report.getId().equalsIgnoreCase(normalized)) {
                return Optional.of(report);
            }
        }
        return Optional.empty();
    }

    /**
     * Returns all reports matching the given status.
     * If status is null, returns all reports.
     */
    public List<ServiceReport> filterByStatus(ReportStatus status) {
        if (status == null) {
            return getAll();
        }
        List<ServiceReport> filtered = new ArrayList<>();
        for (ServiceReport report : reports) {
            if (report.getStatus() == status) {
                filtered.add(report);
            }
        }
        return Collections.unmodifiableList(filtered);
    }

    /**
     * Returns an unmodifiable snapshot of all registered reports.
     */
    public List<ServiceReport> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(reports));
    }
}
