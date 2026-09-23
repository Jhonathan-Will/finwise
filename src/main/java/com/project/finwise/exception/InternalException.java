package com.project.finwise.exception;

/**
 * Exception that handles with errors not mapped in the system, returning the error that happened
 */
public class InternalException extends RuntimeException {
    public InternalException(String message) {
        super(message);
    }
}
