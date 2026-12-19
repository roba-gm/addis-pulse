package com.addispulse.desk.exceptions;

/**
 * Base checked exception for all domain and service errors in AddisPulse.
 */
public class AddisPulseException extends Exception {

    public AddisPulseException(String message) {
        super(message);
    }

    public AddisPulseException(String message, Throwable cause) {
        super(message, cause);
    }
}
