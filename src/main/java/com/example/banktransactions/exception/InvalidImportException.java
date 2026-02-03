package com.example.banktransactions.exception;

public class InvalidImportException extends RuntimeException {
    public InvalidImportException(String message) {
        super(message);
    }
}
