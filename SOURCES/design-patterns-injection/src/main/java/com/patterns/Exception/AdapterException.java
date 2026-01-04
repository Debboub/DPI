package com.patterns.Exception;

public class AdapterException extends RuntimeException {
    public AdapterException(String message) { super(message); }
    public AdapterException(String message, Throwable cause) { super(message, cause); }
}
