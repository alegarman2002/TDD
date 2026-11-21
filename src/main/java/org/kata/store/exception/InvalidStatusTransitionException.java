package org.kata.store.exception;

import org.kata.store.domain.OrderStatus;

public class InvalidStatusTransitionException extends RuntimeException {

    private InvalidStatusTransitionException(String message) {
        super(message);
    }

    public static InvalidStatusTransitionException fromFinalStatus(long orderId, OrderStatus status) {
        return new InvalidStatusTransitionException(
                "Order %d is already %s and cannot change its status".formatted(orderId, status));
    }
}
