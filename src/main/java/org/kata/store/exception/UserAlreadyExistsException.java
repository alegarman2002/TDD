package org.kata.store.exception;

public class UserAlreadyExistsException extends StoreException {

    public UserAlreadyExistsException(long userId) {
        super("User with id %d already exists".formatted(userId));
    }
}
