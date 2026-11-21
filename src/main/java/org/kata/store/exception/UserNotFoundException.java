package org.kata.store.exception;

public class UserNotFoundException extends StoreException {

    public UserNotFoundException(long userId) {
        super("User with id %d does not exist".formatted(userId));
    }
}
