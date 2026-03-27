package com.resumescreener.exception;

public class InvalidJobDescriptionException extends RuntimeException {
    public InvalidJobDescriptionException(String message) { super(message); }
    public InvalidJobDescriptionException(String message, Throwable cause) { super(message, cause); }
}
