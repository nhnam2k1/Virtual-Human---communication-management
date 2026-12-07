package com.example.demo.Exception;

public class DuplicateTopic extends RuntimeException {
    public DuplicateTopic(String message) {
        super(message);
    }
}
