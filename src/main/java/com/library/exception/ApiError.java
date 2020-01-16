package com.library.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Standard API error response structure.
 * 
 * Provides a consistent error format for all API error responses,
 * including validation errors and sub-errors.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "API Error Response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {

    @ApiModelProperty(value = "Timestamp when the error occurred", example = "2020-09-15 10:30:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    @ApiModelProperty(value = "HTTP status code", example = "404")
    private int status;

    @ApiModelProperty(value = "HTTP status reason phrase", example = "Not Found")
    private String error;

    @ApiModelProperty(value = "Error message", example = "Book not found with id: 123")
    private String message;

    @ApiModelProperty(value = "API path that generated the error", example = "/api/v1/books/123")
    private String path;

    @ApiModelProperty(value = "Unique error code for client handling", example = "BOOK_NOT_FOUND")
    private String errorCode;

    @ApiModelProperty(value = "Debug message (only in development)", example = "Stack trace...")
    private String debugMessage;

    @ApiModelProperty(value = "List of validation errors or sub-errors")
    @Builder.Default
    private List<ApiSubError> subErrors = new ArrayList<>();

    /**
     * Constructs an ApiError with basic information.
     * 
     * @param status the HTTP status code
     * @param error the status reason phrase
     * @param message the error message
     * @param path the request path
     */
    public ApiError(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    /**
     * Adds a validation error to the sub-errors list.
     * 
     * @param object the object that failed validation
     * @param field the field that failed validation
     * @param rejectedValue the value that was rejected
     * @param message the validation message
     */
    public void addValidationError(String object, String field, Object rejectedValue, String message) {
        if (subErrors == null) {
            subErrors = new ArrayList<>();
        }
        subErrors.add(new ApiValidationError(object, field, rejectedValue, message));
    }

    /**
     * Adds a validation error for a field.
     * 
     * @param field the field that failed validation
     * @param message the validation message
     */
    public void addValidationError(String field, String message) {
        if (subErrors == null) {
            subErrors = new ArrayList<>();
        }
        subErrors.add(new ApiValidationError(field, message));
    }

    /**
     * Abstract base class for sub-errors.
     */
    public interface ApiSubError {
    }

    /**
     * Validation error details for a specific field.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class ApiValidationError implements ApiSubError {

        @ApiModelProperty(value = "Object name", example = "bookCreateDTO")
        private String object;

        @ApiModelProperty(value = "Field name", example = "isbn")
        private String field;

        @ApiModelProperty(value = "Rejected value", example = "123")
        private Object rejectedValue;

        @ApiModelProperty(value = "Validation message", example = "ISBN must be between 10 and 17 characters")
        private String message;

        /**
         * Constructs a validation error with field and message only.
         * 
         * @param field the field name
         * @param message the validation message
         */
        public ApiValidationError(String field, String message) {
            this.field = field;
            this.message = message;
        }
    }

    /**
     * Creates a builder with the current timestamp set.
     * 
     * @return ApiErrorBuilder with timestamp initialized
     */
    public static ApiErrorBuilder withTimestamp() {
        return ApiError.builder().timestamp(LocalDateTime.now());
    }
}
// Improvement: Add error codes
