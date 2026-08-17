package com.foodordering.exception;

public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException() {
        super("Invalid data");
    }
}
