package org.kata.store.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.exception.UserNotFoundException;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final long USER_ID = 1L;
    private static final long ORDER_ID = 10L;
    private static final BigDecimal PRICE = new BigDecimal("49.99");

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    void shouldRejectOrderForUnknownUser() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        // Act
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> orderService.createOrder(USER_ID, PRICE));

        // Assert
        assertEquals("User with id 1 does not exist", exception.getMessage());
    }

    @Test
    void shouldCreateOrderInDraftForExistingUser() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(orderRepository.nextId()).thenReturn(ORDER_ID);

        // Act
        orderService.createOrder(USER_ID, PRICE);

        // Assert
        verify(orderRepository).save(new Order(ORDER_ID, USER_ID, OrderStatus.DRAFT, PRICE));
    }

    @Test
    void shouldReturnCreatedOrderWithGeneratedId() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(orderRepository.nextId()).thenReturn(ORDER_ID);

        // Act
        Order created = orderService.createOrder(USER_ID, PRICE);

        // Assert
        assertEquals(new Order(ORDER_ID, USER_ID, OrderStatus.DRAFT, PRICE), created);
    }
}
