package org.kata.store;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.exception.UserAlreadyExistsException;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.kata.store.repository.jdbc.JdbcOrderRepository;
import org.kata.store.repository.jdbc.JdbcUserRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration test against a real PostgreSQL started by Testcontainers. Needs Docker: without it, it is skipped.
 */
@Testcontainers(disabledWithoutDocker = true)
class PostgresOrderRegistryIT {

    private static final long USER_ID = 1L;
    private static final BigDecimal PRICE = new BigDecimal("49.99");
    private static final long ORDER_THAT_DOES_NOT_EXIST = 999L;

    @Container
    private static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine").withInitScript("db/schema.sql");

    private DataSource dataSource;
    private OrderRepository orderRepository;
    private UserService userService;
    private OrderService orderService;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource = dataSourceFor(POSTGRES);
        emptyTables();
        UserRepository userRepository = new JdbcUserRepository(dataSource);
        orderRepository = new JdbcOrderRepository(dataSource);
        userService = new UserService(userRepository);
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    void shouldStoreInPostgresAnOrderDeliveredThroughEveryStatus() {
        // Arrange
        userService.register(USER_ID, "Ana", "García");
        Order order = orderService.createOrder(USER_ID, PRICE);

        // Act
        orderService.advanceOrder(order.id());
        orderService.advanceOrder(order.id());
        orderService.advanceOrder(order.id());

        // Assert
        Order stored = orderRepository.findById(order.id()).orElseThrow();
        assertEquals(new Order(order.id(), USER_ID, OrderStatus.DELIVERED, PRICE), stored);
    }

    @Test
    void shouldRejectSecondRegistrationWithTheSameIdStoredInPostgres() {
        // Arrange
        userService.register(USER_ID, "Ana", "García");

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(USER_ID, "Luis", "Pérez"));
    }

    @Test
    void shouldNotFindAnOrderThatWasNeverStored() {
        // Act & Assert
        assertTrue(orderRepository.findById(ORDER_THAT_DOES_NOT_EXIST).isEmpty());
    }

    private static DataSource dataSourceFor(PostgreSQLContainer<?> postgres) {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setUrl(postgres.getJdbcUrl());
        source.setUser(postgres.getUsername());
        source.setPassword(postgres.getPassword());
        return source;
    }

    private void emptyTables() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("TRUNCATE orders, users");
            statement.execute("ALTER SEQUENCE order_id_seq RESTART");
        }
    }
}
