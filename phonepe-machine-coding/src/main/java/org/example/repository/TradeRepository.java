package org.example.repository;

import org.example.model.Trade;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TradeRepository {
    private final Map<String, Trade> trades = new ConcurrentHashMap<>();

    public void save(Trade trade) {
        trades.put(trade.getTradeId(), trade);
    }

    public Collection<Trade> findAll() {
        return trades.values();
    }
}
