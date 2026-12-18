package com.example.order_processing_service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    private final InMemoryOrderRepository orderRepository = mock(InMemoryOrderRepository.class);
    private final OrderService orderService = new OrderService(orderRepository);

    @Test
    void shouldReturnOrderFoundByRepository() {
        Order expected = new Order("ORD-001", OrderStatus.PENDING);
        when(orderRepository.findById("ORD-001")).thenReturn(expected);

        assertEquals(expected, orderService.getOrder("ORD-001"));
        verify(orderRepository).findById("ORD-001");
    }

    @Test
    void shouldThrowOrderNotFoundWhenRepositoryReturnsNull() {
        when(orderRepository.findById("ORD-999")).thenReturn(null);

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrder("ORD-999"));
        verify(orderRepository).findById("ORD-999");
    }
}
