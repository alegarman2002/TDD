package org.kata.store.repository.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.User;
import org.kata.store.repository.RepositoryException;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * The happy path is covered against a real PostgreSQL in PostgresOrderRegistryIT.
 * Here a stubbed DataSource simulates a database that cannot be reached.
 */
@ExtendWith(MockitoExtension.class)
class JdbcUserRepositoryTest {

    private static final long USER_ID = 1L;
    private static final SQLException DATABASE_DOWN = new SQLException("Connection refused");

    @Mock
    private DataSource dataSource;

    private JdbcUserRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        when(dataSource.getConnection()).thenThrow(DATABASE_DOWN);
        repository = new JdbcUserRepository(dataSource);
    }

    @Test
    void shouldWrapDatabaseErrorWhenSavingUser() {
        // Arrange
        User user = new User(USER_ID, "Ana", "García");

        // Act
        RepositoryException error = assertThrows(RepositoryException.class, () -> repository.save(user));

        // Assert
        assertEquals("Could not save user 1", error.getMessage());
        assertSame(DATABASE_DOWN, error.getCause());
    }

    @Test
    void shouldWrapDatabaseErrorWhenCheckingIfUserExists() {
        // Act
        RepositoryException error = assertThrows(RepositoryException.class, () -> repository.existsById(USER_ID));

        // Assert
        assertEquals("Could not check user 1", error.getMessage());
        assertSame(DATABASE_DOWN, error.getCause());
    }
}
