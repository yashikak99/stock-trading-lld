
package org.example.service;

import org.example.enums.OrderStatus;
import org.example.enums.OrderType;
import org.example.model.Order;
import org.example.repository.OrderRepository;
import org.example.repository.TradeRepository;
import org.example.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class TradingService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;

    private final Map<String, OrderBook> orderBooks = new ConcurrentHashMap<>();
    private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    private final OrderMatchingService matchingService;

    public TradingService(UserRepository userRepository,
                          OrderRepository orderRepository,
                          TradeRepository tradeRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.tradeRepository = tradeRepository;
        this.matchingService = new OrderMatchingService(tradeRepository);
    }

    public Order placeOrder(String userId, OrderType type, String symbol, int quantity, double price) {
        System.out.println("\n--- PLACING ORDER ---");
        System.out.println(userId + " | " + type + " : " + quantity + " | " + symbol + " : " + price);

        if (userRepository.findById(userId) == null) {
            throw new IllegalArgumentException("User not registered");
        }
        if (quantity <= 0 || price <= 0) {
            throw new IllegalArgumentException("Invalid order details");
        }

        ReentrantLock lock = locks.computeIfAbsent(symbol, s -> new ReentrantLock());
        lock.lock();

        try {
            Order order = new Order(UUID.randomUUID().toString(), userId, type, symbol, quantity, price);
            OrderBook orderBook = orderBooks.computeIfAbsent(symbol, s -> new OrderBook());

            orderRepository.save(order);
            orderBook.addOrder(order);

            System.out.println("Order placed: " + order.getOrderId());
            matchingService.matchOrders(orderBook);
            System.out.println("Status: " + order.getStatus() + " | Remaining Qty: " + order.getRemainingQuantity());

            return order;
        } finally {
            lock.unlock();
        }
    }

    public void cancelOrder(String userId, String orderId) {
        System.out.println("\n--- CANCELLING ORDER ---");
        System.out.println("Order: " + orderId);

        Order order = orderRepository.findById(orderId);

        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized");
        }

        ReentrantLock lock = locks.get(order.getSymbol());
        if (lock == null) {
            throw new IllegalStateException("Order book not found");
        }
        lock.lock();

        try {
            if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.REJECTED
                    || order.getRemainingQuantity() == 0) {
                throw new IllegalStateException("Order cannot be cancelled");
            }

            orderBooks.get(order.getSymbol()).removeOrder(order);
            order.setStatus(OrderStatus.CANCELLED);

            System.out.println("Order cancelled successfully.");
        } finally {
            lock.unlock();
        }
    }

    public Order modifyOrder(String userId, String orderId, int newQuantity, double newPrice) {
        System.out.println("\n--- MODIFYING ORDER ---");
        System.out.println("Order: " + orderId);

        Order order = orderRepository.findById(orderId);

        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized");
        }
        if (newQuantity <= 0 || newPrice <= 0) {
            throw new IllegalArgumentException("Invalid order details");
        }

        ReentrantLock lock = locks.get(order.getSymbol());
        if (lock == null) {
            throw new IllegalStateException("Order book not found");
        }
        lock.lock();

        try {
            if (order.getStatus() != OrderStatus.ACCEPTED || order.getRemainingQuantity() == 0) {
                throw new IllegalStateException("Order cannot be modified");
            }

            OrderBook orderBook = orderBooks.get(order.getSymbol());

            orderBook.removeOrder(order);

            order.setQuantity(newQuantity);
            order.setRemainingQuantity(newQuantity);
            order.setPrice(newPrice);
            order.setAcceptedAt(LocalDateTime.now());

            orderBook.addOrder(order);

            System.out.println("Updated Price: " + newPrice + " | Updated Quantity: " + newQuantity);

            matchingService.matchOrders(orderBook);

            System.out.println("Status: " + order.getStatus() + " | Remaining Qty: " + order.getRemainingQuantity());
            return order;
        } finally {
            lock.unlock();
        }
    }

    public OrderStatus getOrderStatus(String orderId, String userId) {
        Order order = orderRepository.findById(orderId);

        if (order == null || !order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Order not found");
        }

        return order.getStatus();
    }
}
