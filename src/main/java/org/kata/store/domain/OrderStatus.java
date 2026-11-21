package org.kata.store.domain;

import java.util.Optional;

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

    public Optional<OrderStatus> next() {
        return isFinal() ? Optional.empty() : Optional.of(values()[ordinal() + 1]);
    }
}
