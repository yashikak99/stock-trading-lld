package org.example.repository;

import org.example.model.Order;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OrderRepository {
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    public Order findById(String orderId) {
        return orders.get(orderId);
    }

    public void save(Order order) {
        orders.put(order.getOrderId(), order);
    }

    public Collection<Order> findAll() {
        return orders.values();
    }
}
