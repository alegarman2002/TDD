package org.kata.store.exception;

import java.math.BigDecimal;

public class InvalidPriceException extends RuntimeException {

    private InvalidPriceException(String message) {
        super(message);
    }

    public static InvalidPriceException required() {
        return new InvalidPriceException("Order price is required");
    }

    public static InvalidPriceException notPositive(BigDecimal price) {
        return new InvalidPriceException("Order price must be greater than 0 but was " + price.toPlainString());
    }
}
