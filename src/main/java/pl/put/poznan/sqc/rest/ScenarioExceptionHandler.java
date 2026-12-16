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

    /**
     * Logger used to trace handled request errors.
     */
    private static final Logger logger = LoggerFactory.getLogger(ScenarioExceptionHandler.class);

    /**
     * Handles JSON parsing exceptions raised while deserializing a scenario.
     *
     * @param ex the JSON processing exception
     * @return HTTP 400 response with a structured error body
     */
    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<ErrorResponse> handleJsonProcessingException(JsonProcessingException ex) {
        logger.debug("Invalid scenario JSON received: {}", ex.getOriginalMessage());
        return buildBadRequest("Invalid scenario JSON: " + ex.getOriginalMessage());
    }

    /**
     * Handles unreadable or malformed HTTP request bodies.
     *
     * @param ex the message not readable exception
     * @return HTTP 400 response with a structured error body
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        logger.debug("Unreadable HTTP message: {}", ex.getMessage());
        return buildBadRequest("Malformed or unreadable JSON request body.");
    }

    /**
     * Handles illegal argument exceptions raised during scenario processing.
     *
     * @param ex the illegal argument exception
     * @return HTTP 400 response with a structured error body
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        logger.debug("Invalid scenario argument: {}", ex.getMessage());
        return buildBadRequest(ex.getMessage());
    }

    /**
     * Builds an HTTP 400 Bad Request response with a structured JSON error body.
     *
     * @param message detailed description of what went wrong
     * @return bad request response containing an {@link ErrorResponse} body
     */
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
