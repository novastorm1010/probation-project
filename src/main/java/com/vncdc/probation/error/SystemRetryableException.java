package com.vncdc.probation.error;


public class SystemRetryableException extends RuntimeException {
    public SystemRetryableException(String message, Throwable cause) {
        super(message, cause);
    }
}
