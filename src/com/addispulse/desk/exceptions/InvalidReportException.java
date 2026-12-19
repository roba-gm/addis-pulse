package com.addispulse.desk.exceptions;

/**
 * Thrown when a service report field fails validation rules.
 */
public class InvalidReportException extends AddisPulseException {

    private final String fieldName;

    public InvalidReportException(String fieldName, String message) {
        super("Invalid field '" + fieldName + "': " + message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
