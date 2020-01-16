package com.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a request contains invalid data.
 * 
 * This exception results in an HTTP 400 Bad Request response.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String field;
    private final Object rejectedValue;
    private final String reason;

    /**
     * Constructs a new BadRequestException with a simple message.
     * 
     * @param message the error message
     */
    public BadRequestException(String message) {
        super(message);
        this.field = null;
        this.rejectedValue = null;
        this.reason = message;
    }

    /**
     * Constructs a new BadRequestException with detailed field information.
     * 
     * @param field the field that caused the error
     * @param rejectedValue the value that was rejected
     * @param reason the reason for rejection
     */
    public BadRequestException(String field, Object rejectedValue, String reason) {
        super(String.format("Invalid value '%s' for field '%s': %s", rejectedValue, field, reason));
        this.field = field;
        this.rejectedValue = rejectedValue;
        this.reason = reason;
    }

    /**
     * Constructs a new BadRequestException with a message and cause.
     * 
     * @param message the error message
     * @param cause the underlying cause
     */
    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
        this.field = null;
        this.rejectedValue = null;
        this.reason = message;
    }

    /**
     * Gets the field that caused the error.
     * 
     * @return the field name
     */
    public String getField() {
        return field;
    }

    /**
     * Gets the value that was rejected.
     * 
     * @return the rejected value
     */
    public Object getRejectedValue() {
        return rejectedValue;
    }

    /**
     * Gets the reason for rejection.
     * 
     * @return the reason
     */
    public String getReason() {
        return reason;
    }
}
