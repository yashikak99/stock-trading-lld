package org.example.service;

import lombok.Getter;
import org.example.enums.OrderType;
import org.example.model.Order;

import java.math.BigDecimal;
import java.util.*;

@Getter
public class OrderBook {
    private final NavigableMap<BigDecimal, Queue<Order>> buyOrderBook = new TreeMap<>(Comparator.naturalOrder());
    private final NavigableMap<BigDecimal, Queue<Order>> sellOrderBook = new TreeMap<>();

    public void addOrder(Order order) {
        NavigableMap<BigDecimal, Queue<Order>> orderBook = order.getOrderType() == (OrderType.BUY) ? buyOrderBook : sellOrderBook;
        orderBook.computeIfAbsent(order.getPrice(), price -> new LinkedList<>()).offer(order);

        System.out.println("[ORDER BOOK] Added order " + order.getOrderType() + " OrderId : " + order.getOrderId());
    }

    public void removeOrder(Order order) {
        NavigableMap<BigDecimal, Queue<Order>> orderBook = order.getOrderType() == OrderType.BUY ? buyOrderBook : sellOrderBook;
        Queue<Order> orderQueue = orderBook.get(order.getPrice());

        if(orderQueue != null) {
            orderQueue.remove(order);
            if(orderQueue.isEmpty()) {
                orderBook.remove(order.getPrice());
            }
        }

        System.out.println("[ORDER BOOK] Removed order " + order.getOrderType() + " OrderId: " + order.getOrderId());
    }

}
