package com.project.finwise.exception;

/**
 * Exception thrown when an invalid search parameter is provided.
 * @author Jhonathan
 * @since 1.0
 */
public class InvalidSearchParameterException extends RuntimeException {
    public InvalidSearchParameterException(String message) {
        super(message);
    }

}
