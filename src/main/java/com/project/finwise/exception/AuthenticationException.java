package com.project.finwise.exception;

/**
 *
 * AuthenticationException is throwable when the authentication goes wrong
 * @author Jhonathan
 * @since 1.0
 */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
