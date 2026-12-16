package pl.put.poznan.sqc.rest;

import java.time.Instant;

/**
 * Standard JSON error payload returned by the SQC REST API.
 */
public class ErrorResponse {

    /**
     * HTTP status code of the error response.
     */
    private final int status;

    /**
     * Short HTTP status reason phrase.
     */
    private final String error;

    /**
     * Detailed description of what went wrong.
     */
    private final String message;

    /**
     * UTC timestamp of when the error response was created (ISO-8601 format).
     */
    private final String timestamp;

    /**
     * Creates a new error response with the current UTC timestamp.
     *
     * @param status  HTTP status code
     * @param error   short HTTP status reason phrase
     * @param message detailed description of what went wrong
     */
    public ErrorResponse(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = Instant.now().toString();
    }

    /**
     * Returns the HTTP status code of the error response.
     *
     * @return HTTP status code
     */
    public int getStatus() {
        return status;
    }

    /**
     * Returns the short HTTP status reason phrase.
     *
     * @return HTTP status reason phrase
     */
    public String getError() {
        return error;
    }

    /**
     * Returns the detailed description of what went wrong.
     *
     * @return error message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the UTC timestamp of when the error response was created.
     *
     * @return ISO-8601 timestamp
     */
    public String getTimestamp() {
        return timestamp;
    }
}
