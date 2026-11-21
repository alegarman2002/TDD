package org.kata.store.domain;

import org.kata.store.exception.InvalidPriceException;
import org.kata.store.exception.InvalidStatusTransitionException;

import java.math.BigDecimal;

public record Order(long id, long userId, OrderStatus status, BigDecimal price) {

    public Order {
        requirePositive(price);
    }

    public static Order create(long id, long userId, BigDecimal price) {
        return new Order(id, userId, OrderStatus.DRAFT, price);
    }

    public Order advance() {
        return withStatus(nextStatus());
    }

    public Order moveTo(OrderStatus target) {
        OrderStatus next = nextStatus();
        if (target != next) {
            throw InvalidStatusTransitionException.notAllowed(id, status, target, next);
        }
        return withStatus(target);
    }

    private OrderStatus nextStatus() {
        return status.next()
                .orElseThrow(() -> InvalidStatusTransitionException.fromFinalStatus(id, status));
    }

    private Order withStatus(OrderStatus newStatus) {
        return new Order(id, userId, newStatus, price);
    }

    private static void requirePositive(BigDecimal price) {
        if (price == null) {
            throw InvalidPriceException.required();
        }
        if (price.signum() <= 0) {
            throw InvalidPriceException.notPositive(price);
        }
    }
}
