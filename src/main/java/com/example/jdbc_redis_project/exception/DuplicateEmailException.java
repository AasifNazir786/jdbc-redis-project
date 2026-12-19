package com.example.jdbc_redis_project.exception;

// Thrown when an email is already registered.
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}
