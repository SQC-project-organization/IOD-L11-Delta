package pl.put.poznan.sqc.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Handles invalid JSON and malformed request errors for SQC REST controllers,
 * returning HTTP 400 Bad Request with a structured JSON error body.
 */
@RestControllerAdvice(basePackages = "pl.put.poznan.sqc.rest")
public class ScenarioExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(ScenarioExceptionHandler.class);

    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<ErrorResponse> handleJsonProcessingException(JsonProcessingException ex) {
        logger.debug("Invalid scenario JSON received: {}", ex.getOriginalMessage());
        return buildBadRequest("Invalid scenario JSON: " + ex.getOriginalMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        logger.debug("Unreadable HTTP message: {}", ex.getMessage());
        return buildBadRequest("Malformed or unreadable JSON request body.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        logger.debug("Invalid scenario argument: {}", ex.getMessage());
        return buildBadRequest(ex.getMessage());
    }

    private ResponseEntity<ErrorResponse> buildBadRequest(String message) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                message
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
