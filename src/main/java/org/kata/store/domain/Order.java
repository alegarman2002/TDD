package org.kata.store.domain;

import java.math.BigDecimal;

public record Order(long id, long userId, OrderStatus status, BigDecimal price) {

    public static Order create(long id, long userId, BigDecimal price) {
        return new Order(id, userId, OrderStatus.DRAFT, price);
    }
}
