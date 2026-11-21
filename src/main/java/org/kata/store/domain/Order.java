package org.kata.store.domain;

import org.kata.store.exception.InvalidPriceException;

import java.math.BigDecimal;

public record Order(long id, long userId, OrderStatus status, BigDecimal price) {

    public Order {
        requirePositive(price);
    }

    public static Order create(long id, long userId, BigDecimal price) {
        return new Order(id, userId, OrderStatus.DRAFT, price);
    }

    public Order advance() {
        OrderStatus next = OrderStatus.values()[status.ordinal() + 1];
        return new Order(id, userId, next, price);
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
