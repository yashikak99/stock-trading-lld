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

        TradingService tradingService = new TradingService(orderRepository, tradeRepository);

        User user1 = new User("User1", "John Doe", "9999999999", "john@abc.com");
        User user2 = new User("User2", "Ricky Doe", "9999999999", "ricky@abc.com");

        userRepository.save(user1);
        userRepository.save(user2);

        Order order1 = new Order("Order1", "User1", OrderType.BUY, "GGL", 2, BigDecimal.valueOf(50));
        Order order2 = new Order("Order2", "User2", OrderType.SELL, "GGL", 2, BigDecimal.valueOf(50));

        tradingService.placeOrder(order1);
        tradingService.placeOrder(order2);

        System.out.println("Trades Executed: " + tradeRepository.findAll().size());
    }
}
