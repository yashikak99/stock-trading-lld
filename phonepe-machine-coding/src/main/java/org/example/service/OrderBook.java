package org.example.service;

import lombok.Getter;
import org.example.enums.OrderType;
import org.example.model.Order;

import java.util.*;

@Getter
public class OrderBook {

    private final NavigableMap<Double, Queue<Order>> buyOrders = new TreeMap<>(Comparator.reverseOrder());
    private final NavigableMap<Double, Queue<Order>> sellOrders = new TreeMap<>();

    public void addOrder(Order order) {
        NavigableMap<Double, Queue<Order>> book = order.getOrderType() == OrderType.BUY ? buyOrders : sellOrders;
        book.computeIfAbsent(order.getPrice(), price -> new LinkedList<>()).offer(order);

        System.out.println("[ORDER BOOK] Added " + order.getOrderType() + " order: " + order.getOrderId());
    }

    public void removeOrder(Order order) {
        NavigableMap<Double, Queue<Order>> book = order.getOrderType() == OrderType.BUY ? buyOrders : sellOrders;
        Queue<Order> queue = book.get(order.getPrice());

        if (queue != null) {
            queue.remove(order);
            if (queue.isEmpty()) {
                book.remove(order.getPrice());
            }
        }

        System.out.println("[ORDER BOOK] Removed order: " + order.getOrderId());
    }
}
