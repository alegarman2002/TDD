package org.kata.store.domain;

import org.kata.store.exception.InvalidPriceException;

import java.math.BigDecimal;

public record Order(long id, long userId, OrderStatus status, BigDecimal price) {

    public Order {
        if (price == null) {
            throw new InvalidPriceException("Order price is required");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPriceException("Order price must be greater than 0 but was " + price.toPlainString());
        }
    }

    public static Order create(long id, long userId, BigDecimal price) {
        return new Order(id, userId, OrderStatus.DRAFT, price);
    }
}
