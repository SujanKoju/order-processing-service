package com.example.order_processing_service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderTest {

    @Test
    void shouldRepresentOrderIdAndStatus() {
        Order order = new Order("ORD-001", OrderStatus.PENDING);

        assertEquals("ORD-001", order.id());
        assertEquals(OrderStatus.PENDING, order.status());
    }
}
