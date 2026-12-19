package com.addispulse.desk.contracts;

/**
 * Contract for civic reports that can be assigned and estimated for field dispatch.
 */
public interface Dispatchable {

    /**
     * Estimates the number of hours required to resolve this report.
     */
    int estimateResolutionHours();

    /**
     * Assigns a field worker to this report.
     */
    void assignWorker(String workerName);
}
