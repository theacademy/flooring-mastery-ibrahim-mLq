package com.sg.flooringmastery.service;

import com.sg.flooringmastery.dto.Order;
import com.sg.flooringmastery.dto.Product;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FlooringMasteryServiceLayer {

    // Build a calculated Order preview — NOT persisted yet
    Order calculateOrder(String fullName, LocalDate orderDate, String state,
                         String productType, BigDecimal area);

    // Recalculate costs in place after an edit
    void calculateOrderCosts(Order order);

    // Persist a confirmed new order
    void addOrder(Order order);

    // Retrieve
    Optional<Order> getOrder(LocalDate date, int orderNumber);
    List<Order> getOrdersForDay(LocalDate date);
    int getNextOrderNumber(LocalDate orderDate);
    List<Product> getAllProducts();

    // Edit — saves updated order back to file
    void editOrder(LocalDate date, Order order);

    // Remove — deletes order from file
    void removeOrder(LocalDate date, int orderNumber);

    // Export all in-memory orders to per-date Orders/ files
    void exportAllData();

    // Validation — all throw OrderValidationException on failure
    void validateCustomerName(String fullName) throws OrderValidationException;
    void validateDate(LocalDate date) throws OrderValidationException;
    void validateProductType(String productType) throws OrderValidationException;
    void validateArea(BigDecimal area) throws OrderValidationException;
    void validateState(String state) throws OrderValidationException;
}
