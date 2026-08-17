package com.foodordering.exception;

public class InvalidOrderException extends RuntimeException {

    public InvalidOrderException(String message) {
        super(message);
    }

    public InvalidOrderException() {
        super("Invalid order");
    }
}
