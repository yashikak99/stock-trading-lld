
package org.example.service;

import org.example.enums.OrderStatus;
import org.example.model.Order;
import org.example.model.Trade;
import org.example.repository.TradeRepository;

import java.util.*;

public class OrderMatchingService {

    private final TradeRepository tradeRepository;

    public OrderMatchingService(TradeRepository tradeRepository) {
        this.tradeRepository = tradeRepository;
    }

    public void matchOrders(OrderBook orderBook) {
        NavigableMap<Double, Queue<Order>> buys = orderBook.getBuyOrders();
        NavigableMap<Double, Queue<Order>> sells = orderBook.getSellOrders();

        List<Double> commonPrices = new ArrayList<>(buys.keySet());
        commonPrices.retainAll(sells.keySet());

        for (Double price : commonPrices) {
            Queue<Order> buyQueue = buys.get(price);
            Queue<Order> sellQueue = sells.get(price);

            while (buyQueue != null && sellQueue != null && !buyQueue.isEmpty() && !sellQueue.isEmpty()) {
                Order buy = buyQueue.peek();
                Order sell = sellQueue.peek();

                // Orders from the same user cannot match.
                if (buy.getUserId().equals(sell.getUserId())) {
                    System.out.println("[MATCHING] Skipping orders from the same user.");
                    break;
                }

                int tradedQuantity = Math.min(buy.getRemainingQuantity(), sell.getRemainingQuantity());

                System.out.println("\n[MATCH FOUND] " + buy.getSymbol() + " @ " + price);
                System.out.println("BUY: " + buy.getOrderId() + " | SELL: " + sell.getOrderId());
                System.out.println("Executing Quantity: " + tradedQuantity);

                executeTrade(buy, sell, tradedQuantity, price);

                buy.setRemainingQuantity(buy.getRemainingQuantity() - tradedQuantity);
                sell.setRemainingQuantity(sell.getRemainingQuantity() - tradedQuantity);
                if (buy.getRemainingQuantity() == 0) {
                    buy.setStatus(OrderStatus.COMPLETED);
                }
                if (sell.getRemainingQuantity() == 0) {
                    sell.setStatus(OrderStatus.COMPLETED);
                }

                System.out.println("[EXECUTED] BUY: " + buy.getOrderId() + " | Remaining: " + buy.getRemainingQuantity());
                System.out.println("[EXECUTED] SELL: " + sell.getOrderId() + " | Remaining: " + sell.getRemainingQuantity());

                if (buy.getStatus() == OrderStatus.COMPLETED) {
                    buyQueue.poll();
                    System.out.println("[COMPLETED] BUY order fully executed.");
                }

                if (sell.getStatus() == OrderStatus.COMPLETED) {
                    sellQueue.poll();
                    System.out.println("[COMPLETED] SELL order fully executed.");
                }
            }

            if (buyQueue != null && buyQueue.isEmpty()) {
                buys.remove(price);
            }

            if (sellQueue != null && sellQueue.isEmpty()) {
                sells.remove(price);
            }
        }
    }

    private void executeTrade(Order buy, Order sell, int quantity, double price) {
        Trade trade = new Trade(
                UUID.randomUUID().toString(),
                buy.getOrderId(),
                sell.getOrderId(),
                buy.getSymbol(),
                quantity,
                price
        );

        tradeRepository.save(trade);
        System.out.println("[TRADE CREATED] Trade ID: " + trade.getTradeId() + " | Quantity: " + quantity + " | Price: " + price);
    }
}
