package org.kata.store.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.kata.store.exception.InvalidPriceException;
import org.kata.store.exception.InvalidStatusTransitionException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    private static final long ORDER_ID = 10L;
    private static final long USER_ID = 1L;
    private static final BigDecimal PRICE = new BigDecimal("49.99");

    @Test
    void shouldStartInDraftStatus() {
        // Act
        Order order = Order.create(ORDER_ID, USER_ID, PRICE);

        // Assert
        assertEquals(OrderStatus.DRAFT, order.status());
    }

    @ParameterizedTest(name = "price = {0}")
    @ValueSource(strings = {"0", "0.00", "-0.01", "-1", "-100.50"})
    void shouldRejectPriceLowerOrEqualThanZero(String invalidPrice) {
        // Arrange
        BigDecimal price = new BigDecimal(invalidPrice);

        // Act
        InvalidPriceException exception = assertThrows(InvalidPriceException.class,
                () -> Order.create(ORDER_ID, USER_ID, price));

        // Assert
        assertEquals("Order price must be greater than 0 but was " + invalidPrice, exception.getMessage());
    }

    @Test
    void shouldAcceptSmallestPositivePrice() {
        // Arrange
        BigDecimal oneCent = new BigDecimal("0.01");

        // Act
        Order order = Order.create(ORDER_ID, USER_ID, oneCent);

        // Assert
        assertEquals(oneCent, order.price());
    }

    @Test
    void shouldRejectNullPrice() {
        // Act
        InvalidPriceException exception = assertThrows(InvalidPriceException.class,
                () -> Order.create(ORDER_ID, USER_ID, null));

        // Assert
        assertEquals("Order price is required", exception.getMessage());
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "DRAFT,      PROCESSED",
            "PROCESSED,  DISPATCHED",
            "DISPATCHED, DELIVERED"
    })
    void shouldAdvanceToNextStatus(OrderStatus current, OrderStatus expectedNext) {
        // Arrange
        Order order = orderIn(current);

        // Act
        Order advanced = order.advance();

        // Assert
        assertEquals(expectedNext, advanced.status());
    }

    @Test
    void shouldNotChangeStatusWhenDelivered() {
        // Arrange
        Order delivered = orderIn(OrderStatus.DELIVERED);

        // Act
        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                delivered::advance);

        // Assert
        assertEquals("Order 10 is already DELIVERED and cannot change its status", exception.getMessage());
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "DRAFT,      PROCESSED",
            "PROCESSED,  DISPATCHED",
            "DISPATCHED, DELIVERED"
    })
    void shouldMoveToRequestedStatusWhenItIsTheNextOne(OrderStatus current, OrderStatus target) {
        // Arrange
        Order order = orderIn(current);

        // Act
        Order moved = order.moveTo(target);

        // Assert
        assertEquals(target, moved.status());
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "DRAFT,     DISPATCHED, PROCESSED",
            "DRAFT,     DELIVERED,  PROCESSED",
            "PROCESSED, DELIVERED,  DISPATCHED"
    })
    void shouldNotSkipStatus(OrderStatus current, OrderStatus skippedTarget, OrderStatus expectedNext) {
        // Arrange
        Order order = orderIn(current);

        // Act
        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> order.moveTo(skippedTarget));

        // Assert
        assertEquals("Order 10 cannot move from %s to %s: the next status is %s"
                .formatted(current, skippedTarget, expectedNext), exception.getMessage());
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "PROCESSED,  DRAFT",
            "DISPATCHED, PROCESSED",
            "DISPATCHED, DRAFT"
    })
    void shouldNotMoveBackwards(OrderStatus current, OrderStatus previous) {
        // Arrange
        Order order = orderIn(current);

        // Act & Assert
        assertThrows(InvalidStatusTransitionException.class, () -> order.moveTo(previous));
    }

    @ParameterizedTest(name = "{0} -> {0}")
    @EnumSource(value = OrderStatus.class, names = {"DRAFT", "PROCESSED", "DISPATCHED"})
    void shouldNotMoveToTheSameStatus(OrderStatus current) {
        // Arrange
        Order order = orderIn(current);

        // Act & Assert
        assertThrows(InvalidStatusTransitionException.class, () -> order.moveTo(current));
    }

    @ParameterizedTest(name = "DELIVERED -> {0}")
    @EnumSource(OrderStatus.class)
    void shouldNotMoveDeliveredOrderToAnyStatus(OrderStatus target) {
        // Arrange
        Order delivered = orderIn(OrderStatus.DELIVERED);

        // Act
        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> delivered.moveTo(target));

        // Assert
        assertEquals("Order 10 is already DELIVERED and cannot change its status", exception.getMessage());
    }

    private static Order orderIn(OrderStatus status) {
        return new Order(ORDER_ID, USER_ID, status, PRICE);
    }
}
