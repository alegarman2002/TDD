package org.kata.store.domain;

/**
 * Lifecycle of an order. The declaration order IS the flow:
 * DRAFT -> PROCESSED -> DISPATCHED -> DELIVERED.
 */
public enum OrderStatus {
    DRAFT,
    PROCESSED,
    DISPATCHED,
    DELIVERED;

    public boolean isFinal() {
        return this == DELIVERED;
    }

    public OrderStatus next() {
        return values()[ordinal() + 1];
    }
}
