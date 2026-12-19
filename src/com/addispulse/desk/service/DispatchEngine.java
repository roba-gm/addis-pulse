package com.addispulse.desk.service;

import com.addispulse.desk.exceptions.AddisPulseException;
import com.addispulse.desk.exceptions.InvalidReportException;
import com.addispulse.desk.model.ReportStatus;
import com.addispulse.desk.model.ServiceReport;

/**
 * Coordinates field-worker dispatch and lifecycle state transitions for registered reports.
 */
public class DispatchEngine {

    private final ReportRegistry registry;

    public DispatchEngine(ReportRegistry registry) {
        if (registry == null) {
            throw new IllegalArgumentException("ReportRegistry must not be null.");
        }
        this.registry = registry;
    }

    public ReportRegistry getRegistry() {
        return registry;
    }

    /**
     * Assigns a field worker and transitions the report from OPEN to DISPATCHED.
     */
    public void dispatch(String reportId, String workerName) throws AddisPulseException {
        ServiceReport report = requireExistingReport(reportId);
        if (workerName == null || workerName.trim().isEmpty()) {
            throw new InvalidReportException("workerName", "must not be null or blank.");
        }
        report.transitionTo(ReportStatus.DISPATCHED);
        report.assignWorker(workerName.trim());
    }

    /**
     * Transitions the report from DISPATCHED to RESOLVED.
     */
    public void resolve(String reportId) throws AddisPulseException {
        ServiceReport report = requireExistingReport(reportId);
        report.transitionTo(ReportStatus.RESOLVED);
    }

    /**
     * Transitions the report from RESOLVED to CLOSED.
     */
    public void close(String reportId) throws AddisPulseException {
        ServiceReport report = requireExistingReport(reportId);
        report.transitionTo(ReportStatus.CLOSED);
    }

    private ServiceReport requireExistingReport(String reportId) throws InvalidReportException {
        if (reportId == null || reportId.trim().isEmpty()) {
            throw new InvalidReportException("reportId", "must not be null or blank.");
        }
        return registry.findById(reportId)
                .orElseThrow(() -> new InvalidReportException("reportId",
                        "no report found with ID '" + reportId.trim() + "'."));
    }
}
