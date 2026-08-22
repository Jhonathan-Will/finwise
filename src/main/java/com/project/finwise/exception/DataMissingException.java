package com.project.finwise.exception;

/**
 * DataMissingException handles with the exception when object have some data missing
 * @author Jhonathan
 * @since 1.0
 */
public class DataMissingException extends RuntimeException {
    public DataMissingException(String message) {
        super(message);
    }
}
