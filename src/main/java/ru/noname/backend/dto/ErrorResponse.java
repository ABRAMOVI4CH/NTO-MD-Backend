package ru.noname.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String error,
        String message,
        int status,
        Instant timestamp,
        List<FieldError> details
) {

    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(error, message, status, Instant.now(), null);
    }

    public static ErrorResponse of(int status, String error, String message, List<FieldError> details) {
        return new ErrorResponse(error, message, status, Instant.now(), details);
    }

    public record FieldError(String field, String message) {
    }
}
