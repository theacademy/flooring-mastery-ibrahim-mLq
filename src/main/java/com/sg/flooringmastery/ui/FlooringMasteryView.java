package com.sg.flooringmastery.ui;

import com.sg.flooringmastery.dto.Order;
import com.sg.flooringmastery.dto.Product;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FlooringMasteryView {

    private final UserIO io;

    public FlooringMasteryView(UserIO io) {
        this.io = io;
    }

    public int displayMenu() {
        io.print("* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *");
        io.print(" Welcome to the Flooring Mastery order management system! ");
        io.print("1. Display Orders");
        io.print("2. Add an Order");
        io.print("3. Edit an Order");
        io.print("4. Remove an Order");
        io.print("5. Export All Data");
        io.print("6. Quit");
        io.print("* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *");
        return io.readInt("Please select an option from the above choices.", 1, 6);
    }


    //banners

    public void displayAddOrderBanner() {
        io.print("=== Add Order ===");
    }

    public void displayEditOrderBanner() {
        io.print("=== Edit Order ===");
    }

    public void displayRemoveOrderBanner() {
        io.print("=== Remove Order ===");
    }


    //user inputs

    public LocalDate getOrderDate() {
        return io.readLocalDate("Please enter an order date (MM/DD/YYYY): ");
    }

    public int getOrderNumber() {
        return io.readInt("Please enter the order number: ");
    }

    public String getCustomerName() {
        return io.readString("Please enter customer name: ");
    }

    public String getState() {
        return io.readString("Please enter state abbreviation (e.g. CA): ");
    }

    public void displayProducts(List<Product> products) {
        io.print("=== Available Products ===");
        for (Product p : products) {
            io.print(p.getProductType()
                    + " | Cost/sqft: $" + p.getCostPerSquareFoot()
                    + " | Labor/sqft: $" + p.getLaborCostPerSquareFoot());
        }
    }

    public String getProductType() {
        return io.readString("Please enter product type: ");
    }

    public BigDecimal getArea() {
        return io.readBigDecimal("Please enter flooring area (min 100 sq ft): ");
    }


    //editing an order helper funcs

    public String editCustomerName(String current) {
        return io.readString("Enter customer name (" + current + "): ");
    }

    public String editState(String current) {
        return io.readString("Enter state (" + current + "): ");
    }

    public String editProductType(String current) {
        return io.readString("Enter product type (" + current + "): ");
    }

    public String editArea(BigDecimal current) {
        return io.readString("Enter area (" + current + "): ");
    }

    //displaying options/choices to user

    public void displayOrderSummary(Order order) {
        io.print("=== Order Summary ===");
        io.print("Order Number  : " + order.getOrderNumber());
        io.print("Customer Name : " + order.getCustomerName());
        io.print("State         : " + order.getState());
        io.print("Tax Rate      : " + order.getTaxRate() + "%");
        io.print("Product Type  : " + order.getProductType());
        io.print("Area          : " + order.getArea() + " sq ft");
        io.print("Cost/sqft     : $" + order.getCostPerSquareFoot());
        io.print("Labor/sqft    : $" + order.getLaborCostPerSquareFoot());
        io.print("Material Cost : $" + order.getMaterialCost());
        io.print("Labor Cost    : $" + order.getLaborCost());
        io.print("Tax           : $" + order.getTax());
        io.print("Total         : $" + order.getTotal());
    }

    public void displayOrders(List<Order> orders) {
        io.print("=== Orders ===");
        for (Order o : orders) {
            io.print(o.getOrderNumber()
                    + " | " + o.getCustomerName()
                    + " | " + o.getState()
                    + " | " + o.getProductType()
                    + " | $" + o.getTotal());
        }
    }

    public void displayRemoveResult(Order order) {
        io.print("Order #" + order.getOrderNumber() + " removed successfully.");
    }


    // confirming user choices

    public boolean confirmOrder() {
        String input = io.readString("Place this order? (y/n): ");
        return input.trim().equalsIgnoreCase("y");
    }

    public boolean confirmAddOrder() {
        String input = io.readString("Add this order? (y/n): ");
        return input.trim().equalsIgnoreCase("y");
    }

    public boolean confirmEditOrder() {
        String input = io.readString("Save changes to this order? (y/n): ");
        return input.trim().equalsIgnoreCase("y");
    }

    public boolean confirmRemove() {
        String input = io.readString("Are you sure you want to remove this order? (y/n): ");
        return input.trim().equalsIgnoreCase("y");
    }

    //banner outupt messages

    public void displayErrorMessage(String message) {
        io.print("ERROR: " + message);
    }

    public void displaySuccessMessage(String message) {
        io.print("SUCCESS: " + message);
    }
}