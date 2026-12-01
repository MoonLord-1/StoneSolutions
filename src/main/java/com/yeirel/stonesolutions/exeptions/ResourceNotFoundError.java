package com.yeirel.stonesolutions.exeptions;

public class ResourceNotFoundError extends RuntimeException {
    public ResourceNotFoundError(String message) {
        super(message);
    }
}
