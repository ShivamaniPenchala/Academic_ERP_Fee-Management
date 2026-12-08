package com.academicerp.exception;

/** Thrown when the same record would be saved twice (e.g. same transaction reference). Returns HTTP 409. */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
