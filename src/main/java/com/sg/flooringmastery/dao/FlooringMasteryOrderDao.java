package com.sg.flooringmastery.dao;

import com.sg.flooringmastery.dto.Order;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

public interface FlooringMasteryOrderDao {

    void addOrder(LocalDate date, Order order);
    Optional<Order> getOrder(LocalDate date, int orderNumber);
    Map<Integer, Order> getOrdersForDay(LocalDate date);
    void updateOrder(LocalDate date, Order order);
    void removeOrder(LocalDate date, int orderNumber);
    int getNextOrderNumber(LocalDate orderDate);

    // For export — returns every order across every date (read-only view)
    Map<LocalDate, Map<Integer, Order>> getAllOrders();

    // Persists all in-memory orders to their per-date Orders/ files.
    // Called only when the user explicitly chooses Export All Data.
    void exportAllOrderFiles();
}
