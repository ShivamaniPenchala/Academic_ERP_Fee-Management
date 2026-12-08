package com.academicerp.exception;

/** Thrown when input breaks a business rule (e.g. payment larger than balance). Returns HTTP 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
