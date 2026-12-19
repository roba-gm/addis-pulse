package com.addispulse.desk.exceptions;

/**
 * Thrown when registering a service report whose ID already exists.
 */
public class DuplicateIdException extends AddisPulseException {

    private final String duplicateId;

    public DuplicateIdException(String duplicateId) {
        super("A report with ID '" + duplicateId + "' already exists in the registry.");
        this.duplicateId = duplicateId;
    }

    public String getDuplicateId() {
        return duplicateId;
    }
}
