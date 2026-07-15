package com.khoahd19.ram.exception;

public class AllocationExceededException extends RuntimeException {

    public AllocationExceededException() {
        super("Employee allocation exceeds 100%");
    }

    public AllocationExceededException(String message) {
        super(message);
    }
}
