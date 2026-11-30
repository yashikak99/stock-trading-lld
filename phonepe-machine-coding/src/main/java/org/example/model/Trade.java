package org.example.model;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Trade {
    private String tradeId;
    private String buyerOrderId;
    private String sellerOrderId;
    private String symbol;
    private int quantity;
    private double price;
    private LocalDateTime tradeTimestamp;

    public Trade(String tradeId, String buyerOrderId,
                 String sellerOrderId, String symbol,
                 int quantity, double price) {
        this.tradeId = tradeId;
        this.buyerOrderId = buyerOrderId;
        this.sellerOrderId = sellerOrderId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.tradeTimestamp = LocalDateTime.now();
    }
}
