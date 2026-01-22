package com.ecommerce.orderservice.infrastructure.eventstore;

public class ConcurrencyException extends RuntimeException {
    public ConcurrencyException(String message) {
        super(message);
    }
}
