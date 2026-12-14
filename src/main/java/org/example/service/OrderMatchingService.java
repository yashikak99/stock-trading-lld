package org.example.service;

import org.example.enums.OrderStatus;
import org.example.model.Order;
import org.example.model.Trade;
import org.example.repository.TradeRepository;

import java.math.BigDecimal;
import java.util.*;

public class OrderMatchingService {

    private final TradeRepository tradeRepository;

    public OrderMatchingService(TradeRepository tradeRepository) {
        this.tradeRepository = tradeRepository;
    }

    public void matchOrders(OrderBook orderBook) {
        NavigableMap<BigDecimal, Queue<Order>> buyOrderBook = orderBook.getBuyOrderBook();
        NavigableMap<BigDecimal, Queue<Order>> sellOrderBook = orderBook.getSellOrderBook();

        Set<BigDecimal> commonPrices = new HashSet<>(buyOrderBook.keySet());
        commonPrices.retainAll(sellOrderBook.keySet());

        for(BigDecimal price : commonPrices) {
            Queue<Order> buyQueue = buyOrderBook.get(price);
            Queue<Order> sellQueue = sellOrderBook.get(price);

            while(!buyQueue.isEmpty() && !sellQueue.isEmpty()) {
                Order buyOrder = buyQueue.peek();
                Order sellOrder = sellQueue.peek();

                int tradedQuantity = Math.min(buyOrder.getRemainingQuantity(), sellOrder.getRemainingQuantity());
                executeTrade(buyOrder.getOrderId(), sellOrder.getOrderId(), buyOrder.getSymbol(), tradedQuantity, price);

                System.out.println("BUY: " + buyOrder.getOrderId() + " | SELL: " + sellOrder.getOrderId());
                System.out.println("Executing Quantity: " + tradedQuantity);

                buyOrder.setRemainingQuantity(buyOrder.getRemainingQuantity()-tradedQuantity);
                sellOrder.setRemainingQuantity(sellOrder.getRemainingQuantity()-tradedQuantity);

                if(buyOrder.getRemainingQuantity()==0) {
                    buyOrder.setOrderStatus(OrderStatus.COMPLETED);
                    buyQueue.poll();
                }
                if(sellOrder.getRemainingQuantity()==0) {
                    sellOrder.setOrderStatus(OrderStatus.COMPLETED);
                    sellQueue.poll();
                }

                if(buyQueue.isEmpty()) {
                    buyOrderBook.remove(price);
                }
                if(sellQueue.isEmpty()) {
                    sellOrderBook.remove(price);
                }
            }
        }

    }

    private void executeTrade(String buyerOrderId, String sellerOrderId,
                              String symbol, int quantity, BigDecimal price) {
        Trade trade = new Trade(UUID.randomUUID().toString(), buyerOrderId, sellerOrderId, symbol, quantity, price);
        tradeRepository.save(trade);
        System.out.println("[TRADE CREATED] Trade ID: " + trade.getTradeId() + " | Quantity: " + quantity + " | Price: " + price);
    }

}
