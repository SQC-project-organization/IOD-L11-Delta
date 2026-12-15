package pl.put.poznan.sqc.rest;

import java.time.Instant;

/**
 * Standard JSON error payload returned by the SQC REST API.
 */
public class ErrorResponse {

    private final int status;
    private final String error;
    private final String message;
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

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
