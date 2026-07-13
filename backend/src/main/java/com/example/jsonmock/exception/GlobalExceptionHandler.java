package com.example.jsonmock.exception;

import com.example.jsonmock.dto.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidJsonException.class)
    ResponseEntity<ErrorResponse> handleInvalidJson(InvalidJsonException exception) {
        log.warn("Request rejected code=INVALID_JSON");
        return ResponseEntity.badRequest().body(ErrorResponse.of("INVALID_JSON", exception.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    ResponseEntity<ErrorResponse> handleValidation(Exception exception) {
        log.warn("Request rejected code=VALIDATION_ERROR errorType={}", exception.getClass().getSimpleName());
        Map<String, String> details = new LinkedHashMap<>();
        if (exception instanceof MethodArgumentNotValidException validationException) {
            validationException.getBindingResult().getFieldErrors()
                    .forEach(error -> details.putIfAbsent(error.getField(), error.getDefaultMessage()));
        } else {
            details.put("request", exception.getMessage());
        }
        return ResponseEntity.badRequest().body(new ErrorResponse(
                false, "VALIDATION_ERROR", "Please check the request data", details, Instant.now()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> handleUnreadableBody() {
        log.warn("Request rejected code=INVALID_REQUEST");
        return ResponseEntity.badRequest().body(
                ErrorResponse.of("INVALID_REQUEST", "Request body must be valid JSON"));
    }

    @ExceptionHandler(GeneratedJsonMismatchException.class)
    ResponseEntity<ErrorResponse> handleStructureMismatch(GeneratedJsonMismatchException exception) {
        log.error("Request failed code=STRUCTURE_MISMATCH");
        return ResponseEntity.unprocessableEntity().body(
                ErrorResponse.of("STRUCTURE_MISMATCH", exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleUnexpected(Exception exception) {
        log.error("Unexpected request processing error errorType={}",
                exception.getClass().getSimpleName(), exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ErrorResponse.of("INTERNAL_ERROR", "The request could not be completed. Please try again."));
    }
}
