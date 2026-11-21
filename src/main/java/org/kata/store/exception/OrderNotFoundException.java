package org.kata.store.exception;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(long orderId) {
        super("Order with id %d does not exist".formatted(orderId));
    }
}
