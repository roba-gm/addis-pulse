package com.addispulse.desk.model;

/**
 * Lifecycle states for a civic service report.
 * Legal transitions: OPEN -> DISPATCHED -> RESOLVED -> CLOSED.
 */
public enum ReportStatus {
    OPEN,
    DISPATCHED,
    RESOLVED,
    CLOSED;

    /**
     * Checks whether transitioning from this status to the target status is permitted.
     */
    public boolean canTransitionTo(ReportStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case OPEN -> target == DISPATCHED;
            case DISPATCHED -> target == RESOLVED;
            case RESOLVED -> target == CLOSED;
            case CLOSED -> false;
        };
    }
}
