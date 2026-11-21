package org.kata.store.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.kata.store.exception.InvalidUserException;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserTest {

    private static final long USER_ID = 1L;
    private static final String NAME = "Ana";
    private static final String SURNAME = "García";

    @Test
    void shouldCreateUserWithIdNameAndSurname() {
        // Act
        User user = new User(USER_ID, NAME, SURNAME);

        // Assert
        assertAll(
                () -> assertEquals(USER_ID, user.id()),
                () -> assertEquals(NAME, user.name()),
                () -> assertEquals(SURNAME, user.surname())
        );
    }

    @ParameterizedTest(name = "name = \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "   "})
    void shouldRejectNullOrBlankName(String invalidName) {
        // Act
        InvalidUserException exception = assertThrows(InvalidUserException.class,
                () -> new User(USER_ID, invalidName, SURNAME));

        // Assert
        assertEquals("User name is required", exception.getMessage());
    }

    @ParameterizedTest(name = "surname = \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "   "})
    void shouldRejectNullOrBlankSurname(String invalidSurname) {
        // Act
        InvalidUserException exception = assertThrows(InvalidUserException.class,
                () -> new User(USER_ID, NAME, invalidSurname));

        // Assert
        assertEquals("User surname is required", exception.getMessage());
    }
}
