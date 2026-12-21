package com.example.order_processing_service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryOrderRepository {

    private final ConcurrentMap<String, Order> orders;

    public InMemoryOrderRepository() {
        this(Map.of(
                "ORD-001", new Order("ORD-001", OrderStatus.PENDING),
                "ORD-002", new Order("ORD-002", OrderStatus.PENDING)));
    }

    InMemoryOrderRepository(Map<String, Order> initialOrders) {
        this.orders = new ConcurrentHashMap<>(initialOrders);
    }

    public Order findById(String orderId) {
        return orders.get(orderId);
    }

    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }

    public Order cancelById(String orderId) {
        return orders.compute(orderId, (id, order) -> {
            if (order == null) {
                throw new OrderNotFoundException(id);
            }
            if (order.status() == OrderStatus.CANCELLED) {
                return order;
            }
            if (order.status() != OrderStatus.PENDING) {
                throw new InvalidOrderStateException(id, order.status());
            }
            return new Order(id, OrderStatus.CANCELLED);
        });
    }
}
