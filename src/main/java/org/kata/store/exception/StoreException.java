package org.kata.store.exception;

/**
 * Parent of every business rule violation of the store, so callers can handle them uniformly.
 */
public abstract class StoreException extends RuntimeException {

    protected StoreException(String message) {
        super(message);
    }
}
