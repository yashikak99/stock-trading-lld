In-Memory Stock Trading System LLD

A Java-based, in-memory trading system that allows users to place, modify and cancel stock orders. The system maintains separate order books for each stock symbol and supports order matching, partial execution, order tracking and concurrent operations.

Features

1. Place Orders: Users can place BUY and SELL orders for different stock symbols.
2. Modify Orders: Users can modify eligible active orders.
3. Cancel Orders: Users can cancel orders that have not been fully executed.
4. Order Matching: Automatically matches compatible BUY and SELL orders.
5. Partial Execution: Supports partial order fills by maintaining the remaining quantity.
6. Order Book Management: Maintains a separate order book for every stock symbol.
7. 7. Order Status Tracking: Users can query the current status of their orders.
8. Concurrency Support: Uses per-symbol locks to coordinate concurrent operations and protect shared order-book data.

Tech Stack

Java
Java Collections Framework
ConcurrentHashMap
TreeMap / NavigableMap
Queue / LinkedList
ReentrantLock

Architecture

The system follows a layered design with separate responsibilities for trading operations, order matching, order-book management and data storage


Running the Project

1. Clone the repository.
2. Open the project in IntelliJ IDEA or another Java IDE.
3. Ensure the configured JDK is installed.
4. Build the project using your build tool.
5. Run Main.java to execute the application.
6. Run the JUnit test suite to execute unit and
