package org.example.exception;

public class DeploymentAlreadyCompletedException extends DevOpsException {

    public DeploymentAlreadyCompletedException(String message) {
        super(message);
    }
}
