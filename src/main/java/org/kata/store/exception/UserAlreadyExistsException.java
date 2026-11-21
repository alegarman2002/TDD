package org.kata.store.exception;

public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(long userId) {
        super("User with id %d already exists".formatted(userId));
    }
}
