package com.example.jdbc_redis_project.service;

public class StudentNotFoundException extends RuntimeException{
    
    public StudentNotFoundException(String message) {
        super(message);
    }
}
