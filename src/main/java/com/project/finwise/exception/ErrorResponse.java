package com.project.finwise.exception;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ErrorResponse is a class for model the error response in all project, making a consistent response structure for errors.
 * @author Jhonathan
 * @since 1.0
 */

@Getter
@AllArgsConstructor
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}
