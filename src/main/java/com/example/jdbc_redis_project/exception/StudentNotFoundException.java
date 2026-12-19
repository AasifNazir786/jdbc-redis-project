package com.example.jdbc_redis_project.exception;

// Thrown when a requested student does not exist.
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String message) {
        super(message);
    }
}
