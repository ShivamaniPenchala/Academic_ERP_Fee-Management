package com.academicerp.exception;

/** Thrown when a bill, payment or student does not exist (or does not belong to the user). Returns HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
