package com.academicerp.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * The JSON body sent to the frontend for every error, for example:
 * { "timestamp": "...", "status": 400, "error": "Bad Request",
 *   "message": "Payment amount cannot exceed the remaining balance", "path": "/api/...",
 *   "fieldErrors": { "amount": "must be greater than 0" } }
 */
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> fieldErrors = new HashMap<>();

    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public Map<String, String> getFieldErrors() { return fieldErrors; }
    public void setFieldErrors(Map<String, String> fieldErrors) { this.fieldErrors = fieldErrors; }
}
