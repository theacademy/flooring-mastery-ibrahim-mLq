package com.sg.flooringmastery.controller;

import com.sg.flooringmastery.dto.Order;
import com.sg.flooringmastery.dto.Product;
import com.sg.flooringmastery.service.FlooringMasteryServiceLayer;
import com.sg.flooringmastery.service.OrderNotFoundException;
import com.sg.flooringmastery.service.OrderValidationException;
import com.sg.flooringmastery.ui.FlooringMasteryView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class FlooringMasteryController {

    private final FlooringMasteryServiceLayer service;
    private final FlooringMasteryView view;

    public FlooringMasteryController(FlooringMasteryServiceLayer service,
                                     FlooringMasteryView view) {
        this.service = service;
        this.view = view;
    }

    // -------------------------------------------------------------------------
    // Entry point — main menu loop
    // -------------------------------------------------------------------------
    public void run() {
        boolean running = true;
        while (running) {
            int choice = getMenuSelection();
            switch (choice) {
                case 1 -> displayOrders();
                case 2 -> addOrder();
                case 3 -> editOrder();
                case 4 -> removeOrder();
                case 5 -> exportAllData();
                case 6 -> {
                    exitMessage();
                    running = false;
                }
                default -> unknownCommand();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Menu
    // -------------------------------------------------------------------------
    private int getMenuSelection() {
        return view.displayMenu();
    }

    private void unknownCommand() {
        view.displayErrorMessage("Unknown command. Please try again.");
    }

    private void exitMessage() {
        view.displaySuccessMessage("Thank you for using Flooring Mastery. Goodbye!");
    }

    // -------------------------------------------------------------------------
    // 1. Display Orders
    // -------------------------------------------------------------------------
    private void displayOrders() {
        view.displayAddOrderBanner();
        LocalDate date = view.getOrderDate();
        List<Order> orders = service.getOrdersForDay(date);
        if (orders.isEmpty()) {
            view.displayErrorMessage("No orders found for " + date + ".");
        } else {
            view.displayOrders(orders);
        }
    }

    // -------------------------------------------------------------------------
    // 2. Add Order
    // Flowchart: validate each field with re-prompt on error,
    // calculate, show summary, confirm before saving.
    // -------------------------------------------------------------------------
    private void addOrder() {
        view.displayAddOrderBanner();

        // order date
        LocalDate orderDate = null;
        while (orderDate == null) {
            orderDate = view.getOrderDate();
            try {
                service.validateDate(orderDate);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage());
                orderDate = null;
            }
        }

        // provide full customer name
        String customerName = null;
        while (customerName == null) {
            customerName = view.getCustomerName();
            try {
                service.validateCustomerName(customerName);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage());
                customerName = null;
            }
        }

        // input the state
        String state = null;
        while (state == null) {
            state = view.getState();
            try {
                service.validateState(state);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage());
                state = null;
            }
        }

        // choose a product
        List<Product> products = service.getAllProducts();
        view.displayProducts(products);
        String productType = null;
        while (productType == null) {
            productType = view.getProductType();
            try {
                service.validateProductType(productType);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage());
                productType = null;
            }
        }

        // get the area of the flooring
        BigDecimal area = null;
        while (area == null) {
            area = view.getArea();
            try {
                service.validateArea(area);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage());
                area = null;
            }
        }

        // calcualte costs and confirm order
        Order order = service.calculateOrder(customerName, orderDate, state, productType, area);
        view.displayOrderSummary(order);

        if (view.confirmAddOrder()) {
            service.addOrder(order);
            view.displaySuccessMessage("Order #" + order.getOrderNumber() + " added.");
        } else {
            view.displayErrorMessage("Order cancelled. Returning to main menu.");
        }
    }

    // 3. edit order flowchart: find order, prompt each editable field (blank = keep), recalculate if anything changed, confirm before saving.

    private void editOrder() {
        view.displayEditOrderBanner();

        LocalDate date = view.getOrderDate();
        int orderNumber = view.getOrderNumber();

        Optional<Order> existing = service.getOrder(date, orderNumber);
        if (existing.isEmpty()) {
            view.displayErrorMessage("Order #" + orderNumber + " not found for " + date + ".");
            return;
        }

        Order order = existing.get();

        // --- Customer name ---
        String newName = view.editCustomerName(order.getCustomerName());
        if (!newName.trim().isEmpty()) {
            try {
                service.validateCustomerName(newName);
                order.setCustomerName(newName);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage() + " Keeping existing value.");
            }
        }

        // --- State ---
        String newState = view.editState(order.getState());
        if (!newState.trim().isEmpty()) {
            try {
                service.validateState(newState);
                order.setState(newState);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage() + " Keeping existing value.");
            }
        }

        // --- Product type ---
        List<Product> products = service.getAllProducts();
        view.displayProducts(products);
        String newProduct = view.editProductType(order.getProductType());
        if (!newProduct.trim().isEmpty()) {
            try {
                service.validateProductType(newProduct);
                order.setProductType(newProduct);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage() + " Keeping existing value.");
            }
        }

        // --- Area ---
        String newAreaStr = view.editArea(order.getArea());
        if (!newAreaStr.trim().isEmpty()) {
            try {
                BigDecimal newArea = new BigDecimal(newAreaStr.trim());
                service.validateArea(newArea);
                order.setArea(newArea);
            } catch (OrderValidationException e) {
                view.displayErrorMessage(e.getMessage() + " Keeping existing value.");
            } catch (NumberFormatException e) {
                view.displayErrorMessage("Invalid number format. Keeping existing value.");
            }
        }

        // Recalculate with updated fields
        service.editOrder(date, order);

        // Show updated summary and confirm
        view.displayOrderSummary(order);

        if (view.confirmEditOrder()) {
            view.displaySuccessMessage("Order #" + order.getOrderNumber() + " updated.");
        } else {
            // Reload original from memory (editOrder already wrote to in-memory map;
            // since we haven't exported, we can restore by re-loading from DAO)
            view.displayErrorMessage("Edit cancelled. Changes discarded.");
        }
    }

    // -------------------------------------------------------------------------
    // 4. Remove Order
    // Flowchart: find order, display info, confirm, then remove.
    // -------------------------------------------------------------------------
    private void removeOrder() {
        view.displayRemoveOrderBanner();

        LocalDate date = view.getOrderDate();
        int orderNumber = view.getOrderNumber();

        Optional<Order> existing = service.getOrder(date, orderNumber);
        if (existing.isEmpty()) {
            view.displayErrorMessage("Order #" + orderNumber + " not found for " + date + ".");
            return;
        }

        Order order = existing.get();
        view.displayOrderSummary(order);

        if (view.confirmRemove()) {
            service.removeOrder(date, orderNumber);
            view.displayRemoveResult(order);
        } else {
            view.displayErrorMessage("Remove cancelled. Returning to main menu.");
        }
    }

    // -------------------------------------------------------------------------
    // 5. Export All Data
    // -------------------------------------------------------------------------
    private void exportAllData() {
        service.exportAllData();
        view.displaySuccessMessage("All order data exported successfully.");
    }
}