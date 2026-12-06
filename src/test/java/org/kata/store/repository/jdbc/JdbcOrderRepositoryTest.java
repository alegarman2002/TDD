package org.kata.store.repository.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.Order;
import org.kata.store.repository.RepositoryException;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.math.BigDecimal;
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
class JdbcOrderRepositoryTest {

    private static final long ORDER_ID = 7L;
    private static final SQLException DATABASE_DOWN = new SQLException("Connection refused");

    @Mock
    private DataSource dataSource;

    private JdbcOrderRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        when(dataSource.getConnection()).thenThrow(DATABASE_DOWN);
        repository = new JdbcOrderRepository(dataSource);
    }

    @Test
    void shouldWrapDatabaseErrorWhenGeneratingNextId() {
        // Act
        RepositoryException error = assertThrows(RepositoryException.class, () -> repository.nextId());

        // Assert
        assertEquals("Could not generate an order id", error.getMessage());
        assertSame(DATABASE_DOWN, error.getCause());
    }

    @Test
    void shouldWrapDatabaseErrorWhenSavingOrder() {
        // Arrange
        Order order = Order.create(ORDER_ID, 1L, new BigDecimal("49.99"));

        // Act
        RepositoryException error = assertThrows(RepositoryException.class, () -> repository.save(order));

        // Assert
        assertEquals("Could not save order 7", error.getMessage());
        assertSame(DATABASE_DOWN, error.getCause());
    }

    @Test
    void shouldWrapDatabaseErrorWhenFindingOrder() {
        // Act
        RepositoryException error = assertThrows(RepositoryException.class, () -> repository.findById(ORDER_ID));

        // Assert
        assertEquals("Could not find order 7", error.getMessage());
        assertSame(DATABASE_DOWN, error.getCause());
    }
}
