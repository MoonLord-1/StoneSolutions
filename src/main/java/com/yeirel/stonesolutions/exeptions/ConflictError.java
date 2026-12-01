package com.yeirel.stonesolutions.exeptions;

public class ConflictError extends RuntimeException {
    public ConflictError(String message) {
        super(message);
    }
}
