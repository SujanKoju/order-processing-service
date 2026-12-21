package com.example.order_processing_service;

import java.util.Map;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryOrderRepositoryTest {

    @Test
    void shouldFindAllSeededOrders() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        List<Order> orders = repository.findAll();

        assertEquals(2, orders.size());
        assertTrue(orders.contains(new Order("ORD-001", OrderStatus.PENDING)));
        assertTrue(orders.contains(new Order("ORD-002", OrderStatus.PENDING)));
    }

    @Test
    void shouldReturnEmptyListWhenFindAllRepositoryIsEmpty() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository(Map.of());

        assertEquals(List.of(), repository.findAll());
    }

    @Test
    void shouldSeedBothOrdersAsPending() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        assertEquals(new Order("ORD-001", OrderStatus.PENDING), repository.findById("ORD-001"));
        assertEquals(new Order("ORD-002", OrderStatus.PENDING), repository.findById("ORD-002"));
    }

    @Test
    void shouldReturnNullForUnknownOrderWithoutCreatingIt() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        assertNull(repository.findById("ORD-999"));
    }

    @Test
    void shouldCancelPendingOrder() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        assertEquals(new Order("ORD-001", OrderStatus.CANCELLED), repository.cancelById("ORD-001"));
        assertEquals(new Order("ORD-001", OrderStatus.CANCELLED), repository.findById("ORD-001"));
    }

    @Test
    void shouldTreatRepeatedCancellationAsSuccess() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        Order firstCancellation = repository.cancelById("ORD-001");

        assertEquals(firstCancellation, repository.cancelById("ORD-001"));
        assertEquals(new Order("ORD-001", OrderStatus.CANCELLED), repository.findById("ORD-001"));
    }

    @Test
    void shouldThrowWhenCancellingUnknownOrder() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        assertThrows(OrderNotFoundException.class, () -> repository.cancelById("ORD-999"));
        assertNull(repository.findById("ORD-999"));
    }

    @Test
    void shouldRejectCancellationWhenOrderIsNotPendingOrCancelled() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository(Map.of(
                "ORD-003", new Order("ORD-003", OrderStatus.PROCESSING)));

        assertThrows(InvalidOrderStateException.class, () -> repository.cancelById("ORD-003"));
        assertEquals(new Order("ORD-003", OrderStatus.PROCESSING), repository.findById("ORD-003"));
    }
}
