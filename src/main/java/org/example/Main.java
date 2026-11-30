package org.example;

import org.example.enums.OrderType;
import org.example.model.User;
import org.example.repository.OrderRepository;
import org.example.repository.TradeRepository;
import org.example.repository.UserRepository;
import org.example.service.TradingService;

public class Main {
    public static void main(String[] args) {
        UserRepository userRepository = new UserRepository();
        OrderRepository orderRepository = new OrderRepository();
        TradeRepository tradeRepository = new TradeRepository();

        User user1 = new User("U1", "Aman", "9999999999", "aman@test.com");
        User user2 = new User("U2", "Rahul", "8888888888", "rahul@test.com");

        userRepository.save(user1);
        userRepository.save(user2);

        TradingService tradingService = new TradingService(userRepository, orderRepository, tradeRepository);
        tradingService.placeOrder("U1", OrderType.BUY, "RELIANCE", 10, 100);
        tradingService.placeOrder("U2", OrderType.SELL, "RELIANCE", 6, 100);

        System.out.println("Trades executed: " + tradeRepository.findAll().size());
    }
}