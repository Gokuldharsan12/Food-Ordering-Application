package com.foodordering.exception;

public class IdNotFoundException extends RuntimeException {

    public IdNotFoundException(String message) {
        super(message);
    }

    public IdNotFoundException() {
        super("ID not found");
    }
}
