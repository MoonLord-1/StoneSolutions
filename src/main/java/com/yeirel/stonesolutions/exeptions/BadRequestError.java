package com.yeirel.stonesolutions.exeptions;

public class BadRequestError extends RuntimeException {
    public BadRequestError(String message) {
        super(message);
    }
}
