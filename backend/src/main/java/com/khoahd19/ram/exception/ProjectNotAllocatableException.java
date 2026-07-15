package com.khoahd19.ram.exception;

public class ProjectNotAllocatableException extends RuntimeException {

    public ProjectNotAllocatableException(String projectCode) {
        super("Cannot allocate resource to COMPLETED project: " + projectCode);
    }
}
