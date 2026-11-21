package org.kata.store;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.exception.UserAlreadyExistsException;
import org.kata.store.exception.UserNotFoundException;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.kata.store.repository.inmemory.InMemoryOrderRepository;
import org.kata.store.repository.inmemory.InMemoryUserRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration test: real services wired to real (in-memory) repositories, no test doubles.
 */
class OrderRegistryIT {

    private static final long USER_ID = 1L;
    private static final BigDecimal PRICE = new BigDecimal("49.99");

    private OrderRepository orderRepository;
    private UserService userService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        UserRepository userRepository = new InMemoryUserRepository();
        orderRepository = new InMemoryOrderRepository();
        userService = new UserService(userRepository);
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    void shouldDeliverAnOrderOfARegisteredUserGoingThroughEveryStatus() {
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
    void shouldRejectOrderOfUnregisteredUser() {
        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> orderService.createOrder(USER_ID, PRICE));
    }

    @Test
    void shouldRejectSecondRegistrationWithTheSameId() {
        // Arrange
        userService.register(USER_ID, "Ana", "García");

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(USER_ID, "Luis", "Pérez"));
    }
}
