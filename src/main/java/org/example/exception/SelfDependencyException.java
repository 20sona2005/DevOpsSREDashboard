package org.example.exception;

public class SelfDependencyException extends DevOpsException {

    public SelfDependencyException(String message) {
        super(message);
    }
}
