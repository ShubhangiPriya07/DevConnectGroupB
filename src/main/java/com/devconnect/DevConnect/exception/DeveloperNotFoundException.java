package com.devconnect.DevConnect.exception;

public class DeveloperNotFoundException extends RuntimeException {
    public DeveloperNotFoundException(Long developerId) {
        super("Developer not found with id: " + developerId);
    }
}
