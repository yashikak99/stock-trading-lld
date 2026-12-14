package org.example.service;

import org.example.enums.OrderStatus;
import org.example.model.Order;
import org.example.repository.OrderRepository;
import org.example.repository.TradeRepository;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class TradingService {
    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;
    private final OrderMatchingService orderMatchingService;

    private final Map<String, OrderBook> orderBookMap = new ConcurrentHashMap<>();
    private final Map<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

    public TradingService(OrderRepository orderRepository, TradeRepository tradeRepository) {
        this.orderRepository = orderRepository;
        this.tradeRepository = tradeRepository;
        this.orderMatchingService = new OrderMatchingService(tradeRepository);
    }

    public void placeOrder(Order order) {
        System.out.println("---Placing Order---");

        ReentrantLock lock = lockMap.computeIfAbsent(order.getSymbol(), s -> new ReentrantLock());
        lock.lock();

        try{
            orderRepository.save(order);
            OrderBook orderBook = orderBookMap.computeIfAbsent(order.getSymbol(), s->new OrderBook());
            orderBook.addOrder(order);
            orderMatchingService.matchOrders(orderBook);

        } finally {
            lock.unlock();
        }
    }

    public void cancelOrder(String orderId) {
        System.out.println("---Cancelling Order---");

        Order order = orderRepository.findById(orderId);

        ReentrantLock lock = lockMap.get(order.getSymbol());
        lock.lock();

        try {
            orderBookMap.get(order.getSymbol()).removeOrder(order);
            order.setOrderStatus(OrderStatus.CANCELLED);
        } finally {
            lock.unlock();
        }
    }

    public Order modifyOrder(Order order, int newQuantity, BigDecimal newPrice) {
        System.out.println("---Modifying Order---");


        ReentrantLock lock = lockMap.get(order.getSymbol());
        lock.lock();

        try {
            if (order.getOrderStatus() == OrderStatus.REJECTED ||
                    order.getOrderStatus() == OrderStatus.COMPLETED || order.getOrderStatus() == OrderStatus.CANCELLED) {
                return order;
            }

            OrderBook orderBook = orderBookMap.get(order.getSymbol());
            orderBook.removeOrder(order);

            order.setPrice(newPrice);
            order.setQuantity(newQuantity);
            order.setRemainingQuantity(newQuantity);

            orderBook.addOrder(order);
            orderMatchingService.matchOrders(orderBook);

            return order;
        } finally {
            lock.unlock();
        }
    }

    public OrderStatus getOrderStatus(String orderId) {
        Order order = orderRepository.findById(orderId);
        return order.getOrderStatus();
    }

}
