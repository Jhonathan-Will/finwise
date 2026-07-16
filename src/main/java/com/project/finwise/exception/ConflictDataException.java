package com.project.finwise.exception;

/**
 * 
 * ConflictDataException handles with the exception when a conflic data is found
 * @author Jhonathan
 * @since 1.0
 */
public class ConflictDataException extends RuntimeException {
    public ConflictDataException(String message) {
        super(message);
    }

}
