package com.addispulse.desk.exceptions;

import com.addispulse.desk.model.ReportStatus;

/**
 * Thrown when a report lifecycle transition violates allowed state rules.
 */
public class UnauthorizedTransitionException extends AddisPulseException {

    private final ReportStatus currentStatus;
    private final ReportStatus targetStatus;

    public UnauthorizedTransitionException(ReportStatus currentStatus, ReportStatus targetStatus) {
        super("Transition from " + currentStatus + " to " + targetStatus + " is not permitted.");
        this.currentStatus = currentStatus;
        this.targetStatus = targetStatus;
    }

    public ReportStatus getCurrentStatus() {
        return currentStatus;
    }

    public ReportStatus getTargetStatus() {
        return targetStatus;
    }
}
