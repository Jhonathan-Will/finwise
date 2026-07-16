package com.project.finwise.exception;

/**
 * Exception thrown when a requested resource is not found.
 * @author Jhonathan
 * @since 1.0
 */

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

}
