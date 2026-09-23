package com.project.finwise.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

/**
 * 
 * GlobalExceptionHandler is a class that handles exception for the application, centralizing the exception handling logic and providing a consistent response structure for errors.
 * @author Jhonathan
 * @since 1.0
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles with the ResourceNotFoundException, returning a ResponseEntity with an ErrorResponse object
     * @param ex Example of the exception that was thrown
     * @param request The path of the request that cause the exception
     * @return ResponseEntity with an ErrorResponse object and the HTTP status code NOT_FOUND
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.NOT_FOUND.value(),
            HttpStatus.NOT_FOUND.getReasonPhrase(),
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles with the InvalidSearchParameterException, returning a ResponseEntity with an ErrorResponse object
     * @param ex Example of the exception that was thrown
     * @param request The path of the request that cause the exception
     * @return ResponseEntity with an ErrorResponse object and the HTTP status code BAD_REQUEST
     */
    @ExceptionHandler(InvalidSearchParameterException.class)
    public ResponseEntity<ErrorResponse> handleInvalidSearchParameterException(InvalidSearchParameterException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles with the ConflictDataException, returning a ResponseEntity with an ErrorResponse object
     * @param ex Example of the exception that was thrown
     * @param request The path of the request that cause the exception
     * @return ResponseEntity with an ErrorResponse object and the HTTP status code CONFLICT
     */
    @ExceptionHandler(ConflictDataException.class)
    public ResponseEntity<ErrorResponse> handleConflictDataException(ConflictDataException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.CONFLICT.value(),
            HttpStatus.CONFLICT.getReasonPhrase(),
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle with the exception of objects that have some data missing, returning a ResponseEntity with a ErrorResponse object
     * @param ex Example of the exception that was thrown
     * @param request The path of the request that cause the exception
     * @return ResponseEntity with an ErrorResponse object and the HTTP status code UNPROCESSABLE_CONTENT
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleDataMissingException(DataMissingException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.UNPROCESSABLE_CONTENT.value(),
                HttpStatus.UNPROCESSABLE_CONTENT.getReasonPhrase(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_CONTENT);
    }

    /**
     * Handle with the conflicts in the authentication, returning a ResponseEntity with a ErrorResponse object
     * @param ex Example of the exception that was thrown
     * @param request The path of the request that cause the exception
     * @return ResponseEntity with an ErrorResponse object and the HTTP status code UNAUTHORIZED
     */
    @ExceptionHandler(DataMissingException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles with the exception in general, returning a ResponseEntity with an ErrorResponse object
     * @param ex Example of the exception that was thrown
     * @param request The path of the request that cause the exception
     * @return ResponseEntity with an ErrorResponse object and the HTTP status code iNTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternalException(
            Exception ex, WebRequest request) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles with the exception in general, returning a ResponseEntity with an ErrorResponse object
     * @param ex Example of the exception that was thrown
     * @param request The path of the request that cause the exception
     * @return ResponseEntity with an ErrorResponse object and the HTTP status code iNTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, WebRequest request) {

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
            "Ocorreu um erro inesperado. Tente novamente mais tarde.",
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
