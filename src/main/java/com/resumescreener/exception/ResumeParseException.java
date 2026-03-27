package com.resumescreener.exception;

public class ResumeParseException extends RuntimeException {
    public ResumeParseException(String message) { super(message); }
    public ResumeParseException(String message, Throwable cause) { super(message, cause); }
}
