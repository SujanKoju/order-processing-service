package com.example.order_processing_service;

import java.util.List;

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

    @Test
    void shouldReturnAllOrdersFromRepository() {
        List<Order> expected = List.of(
                new Order("ORD-001", OrderStatus.PENDING),
                new Order("ORD-002", OrderStatus.PENDING));
        when(orderRepository.findAll()).thenReturn(expected);

        assertEquals(expected, orderService.getAllOrders());
        verify(orderRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryIsEmpty() {
        when(orderRepository.findAll()).thenReturn(List.of());

        assertEquals(List.of(), orderService.getAllOrders());
        verify(orderRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryReturnsNull() {
        when(orderRepository.findAll()).thenReturn(null);

        assertEquals(List.of(), orderService.getAllOrders());
        verify(orderRepository).findAll();
    }
}
