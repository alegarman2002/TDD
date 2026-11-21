package org.kata.store.exception;

public class InvalidUserException extends RuntimeException {

    private InvalidUserException(String message) {
        super(message);
    }

    public static InvalidUserException requiredField(String field) {
        return new InvalidUserException("User %s is required".formatted(field));
    }
}
