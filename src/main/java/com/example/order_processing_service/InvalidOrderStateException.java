package com.example.order_processing_service;

public class InvalidOrderStateException extends RuntimeException {

    public InvalidOrderStateException(String orderId, OrderStatus status) {
        super("Order " + orderId + " cannot be cancelled while in status " + status);
    }
}
