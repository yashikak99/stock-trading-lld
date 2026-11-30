package org.example.model;

import lombok.Getter;
import lombok.Setter;
import org.example.enums.OrderStatus;
import org.example.enums.OrderType;

import java.time.LocalDateTime;

@Getter
@Setter
public class Order {
    private String orderId;
    private String userId;
    private OrderType orderType;
    private String symbol;
    private int quantity;
    private int remainingQuantity;
    private double price;
    private LocalDateTime acceptedAt;
    private OrderStatus status;

    public Order(String orderId, String userId,
                 OrderType orderType, String symbol,
                 int quantity, double price) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderType = orderType;
        this.symbol = symbol;
        this.quantity = quantity;
        this.remainingQuantity = quantity;
        this.price = price;
        this.acceptedAt = LocalDateTime.now();
        this.status = OrderStatus.ACCEPTED;
    }
}
