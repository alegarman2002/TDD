package org.kata.store.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.exception.InvalidPriceException;
import org.kata.store.exception.InvalidStatusTransitionException;
import org.kata.store.exception.OrderNotFoundException;
import org.kata.store.exception.UserNotFoundException;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
        verify(orderRepository).save(orderIn(OrderStatus.DRAFT));
    }

    @Test
    void shouldReturnCreatedOrderWithGeneratedId() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(orderRepository.nextId()).thenReturn(ORDER_ID);

        // Act
        Order created = orderService.createOrder(USER_ID, PRICE);

        // Assert
        assertEquals(orderIn(OrderStatus.DRAFT), created);
    }

    @Test
    void shouldNotSaveOrderWhenUserDoesNotExist() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        // Act
        assertThrows(UserNotFoundException.class, () -> orderService.createOrder(USER_ID, PRICE));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldRejectOrderWithInvalidPrice() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        InvalidPriceException exception = assertThrows(InvalidPriceException.class,
                () -> orderService.createOrder(USER_ID, BigDecimal.ZERO));

        // Assert
        assertEquals("Order price must be greater than 0 but was 0", exception.getMessage());
    }

    @Test
    void shouldNotSaveOrderWithInvalidPrice() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        assertThrows(InvalidPriceException.class, () -> orderService.createOrder(USER_ID, BigDecimal.ZERO));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldAdvanceOrderToNextStatus() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderIn(OrderStatus.DRAFT)));

        // Act
        orderService.advanceOrder(ORDER_ID);

        // Assert
        verify(orderRepository).save(orderIn(OrderStatus.PROCESSED));
    }

    @Test
    void shouldRejectAdvanceOfUnknownOrder() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        // Act
        OrderNotFoundException exception = assertThrows(OrderNotFoundException.class,
                () -> orderService.advanceOrder(ORDER_ID));

        // Assert
        assertEquals("Order with id 10 does not exist", exception.getMessage());
    }

    @Test
    void shouldChangeOrderStatusWhenTargetIsTheNextOne() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderIn(OrderStatus.PROCESSED)));

        // Act
        orderService.changeStatus(ORDER_ID, OrderStatus.DISPATCHED);

        // Assert
        verify(orderRepository).save(orderIn(OrderStatus.DISPATCHED));
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderIn(OrderStatus.DRAFT)));

        // Act
        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> orderService.changeStatus(ORDER_ID, OrderStatus.DELIVERED));

        // Assert
        assertEquals("Order 10 cannot move from DRAFT to DELIVERED: the next status is PROCESSED",
                exception.getMessage());
    }

    @Test
    void shouldNotSaveOrderWhenTransitionIsInvalid() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderIn(OrderStatus.DRAFT)));

        // Act
        assertThrows(InvalidStatusTransitionException.class,
                () -> orderService.changeStatus(ORDER_ID, OrderStatus.DELIVERED));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldNotSaveDeliveredOrderWhenAdvancing() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderIn(OrderStatus.DELIVERED)));

        // Act
        assertThrows(InvalidStatusTransitionException.class, () -> orderService.advanceOrder(ORDER_ID));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    private static Order orderIn(OrderStatus status) {
        return new Order(ORDER_ID, USER_ID, status, PRICE);
    }
}
