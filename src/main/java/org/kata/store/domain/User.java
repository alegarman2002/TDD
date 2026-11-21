package org.kata.store.domain;

import org.kata.store.exception.InvalidUserException;

public record User(long id, String name, String surname) {

    public User {
        requireText(name, "name");
        requireText(surname, "surname");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw InvalidUserException.requiredField(field);
        }
    }
}
