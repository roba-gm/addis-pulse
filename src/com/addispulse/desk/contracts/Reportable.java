package com.addispulse.desk.contracts;

/**
 * Contract for civic reports that can be summarized in tables and formatted as detail cards.
 */
public interface Reportable {

    /**
     * Returns a table-row representation:
     * [ID, Category, Title, Location, Status, Severity, Est. Hours, Assigned Worker].
     */
    String[] toSummaryRow();

    /**
     * Returns a formatted multi-line detail card for display in the console.
     */
    String formatDetailCard();
}
