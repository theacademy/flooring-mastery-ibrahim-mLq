package com.sg.flooringmastery.service;

import com.sg.flooringmastery.dao.FlooringMasteryOrderDao;
import com.sg.flooringmastery.dao.FlooringMasteryProductDao;
import com.sg.flooringmastery.dao.FlooringMasteryTaxDao;
import com.sg.flooringmastery.dto.Order;
import com.sg.flooringmastery.dto.Product;
import com.sg.flooringmastery.dto.Tax;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FlooringMasteryServiceLayerImpl implements FlooringMasteryServiceLayer {

    private final FlooringMasteryOrderDao orderDao;
    private final FlooringMasteryProductDao productDao;
    private final FlooringMasteryTaxDao taxDao;

    public FlooringMasteryServiceLayerImpl(FlooringMasteryOrderDao orderDao, FlooringMasteryProductDao productDao, FlooringMasteryTaxDao taxDao) {
        this.orderDao = orderDao;
        this.productDao = productDao;
        this.taxDao = taxDao;
    }

    // -------------------------------------------------------------------------
    // Order calculation
    // Returns a fully populated Order preview — NOT yet persisted.
    // The controller shows a summary and asks the user to confirm before
    // calling addOrder(), matching the flowchart confirm step.
    // -------------------------------------------------------------------------
    @Override
    public Order calculateOrder(String fullName, LocalDate orderDate, String state, String productType, BigDecimal area) {
        Order order = new Order();
        order.setOrderNumber(orderDao.getNextOrderNumber(orderDate));
        order.setCustomerName(fullName);
        order.setOrderDate(orderDate);
        order.setState(state);
        order.setProductType(productType);
        order.setArea(area);

        Tax tax = taxDao.getTax(state);
        order.setTaxRate(tax.getTaxRate());

        Product product = productDao.getProduct(productType);
        order.setCostPerSquareFoot(product.getCostPerSquareFoot());
        order.setLaborCostPerSquareFoot(product.getLaborCostPerSquareFoot());

        calculateOrderCosts(order);
        return order;
    }

    /**
     * Recalculates the four derived fields on an order using the spec formulae:
     *   MaterialCost = Area * CostPerSquareFoot
     *   LaborCost    = Area * LaborCostPerSquareFoot
     *   Tax          = (MaterialCost + LaborCost) * (TaxRate / 100)
     *   Total        = MaterialCost + LaborCost + Tax
     *
     * Called both when building a new order and after any edit that changes
     * state, product type, or area.
     */
    @Override
    public void calculateOrderCosts(Order order) {
        BigDecimal materialCost = order.getArea()
                .multiply(order.getCostPerSquareFoot())
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal laborCost = order.getArea()
                .multiply(order.getLaborCostPerSquareFoot())
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal tax = materialCost.add(laborCost)
                .multiply(order.getTaxRate()
                        .divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal total = materialCost.add(laborCost).add(tax)
                .setScale(2, RoundingMode.HALF_UP);

        order.setMaterialCost(materialCost);
        order.setLaborCost(laborCost);
        order.setTax(tax);
        order.setTotal(total);
    }




    @Override
    public void addOrder(Order order) {
        orderDao.addOrder(order.getOrderDate(), order);
    }

    @Override
    public Optional<Order> getOrder(LocalDate date, int orderNumber) {
        return orderDao.getOrder(date, orderNumber);
    }

    @Override
    public List<Order> getOrdersForDay(LocalDate date) {
        return new ArrayList<>(orderDao.getOrdersForDay(date).values());
    }

    @Override
    public int getNextOrderNumber(LocalDate orderDate) {
        return orderDao.getNextOrderNumber(orderDate);
    }

    @Override
    public List<Product> getAllProducts() {
        return productDao.getAllProducts();
    }

    /**
     * Edit — re-fetches tax and product data if state/productType changed,
     * recalculates costs, then persists via updateOrder.
     */
    @Override
    public void editOrder(LocalDate date, Order order) {
        // Refresh tax rate in case state changed
        Tax tax = taxDao.getTax(order.getState());
        order.setTaxRate(tax.getTaxRate());

        // Refresh product costs in case product type changed
        Product product = productDao.getProduct(order.getProductType());
        order.setCostPerSquareFoot(product.getCostPerSquareFoot());
        order.setLaborCostPerSquareFoot(product.getLaborCostPerSquareFoot());

        // Recalculate derived cost fields
        calculateOrderCosts(order);

        orderDao.updateOrder(date, order);
    }

    @Override
    public void removeOrder(LocalDate date, int orderNumber) {
        orderDao.removeOrder(date, orderNumber);
    }

    // -------------------------------------------------------------------------
    // Export — persists all in-memory orders to per-date Orders/ files.
    // Delegates entirely to the DAO which knows the file format and paths.
    // The Backup/ directory is NOT used.
    // -------------------------------------------------------------------------
    @Override
    public void exportAllData() {
        orderDao.exportAllOrderFiles();
    }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    @Override
    public void validateDate(LocalDate date) throws OrderValidationException {
        if (date == null) {
            throw new OrderValidationException("Date cannot be empty.");
        }
        // must be in the future, not accepting past or today's date
        if (!date.isAfter(LocalDate.now())) {
            throw new OrderValidationException("Order date must be in the future.");
        }
    }

    @Override
    public void validateCustomerName(String name) throws OrderValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new OrderValidationException("You must provide a name for this order.");
        }
        // letters, digits, spaces, period, comma only
        if (!name.matches("[a-zA-Z0-9., ]+")) {
            throw new OrderValidationException("Customer name may only contain letters, numbers, spaces, periods, and commas.");
        }
    }

    @Override
    public void validateState(String state) throws OrderValidationException {
        if (state == null || state.trim().isEmpty()) {
            throw new OrderValidationException("Please enter the state you would like to order to.");
        }
        // state must exist in the tax.txt already
        if (taxDao.getTax(state) == null) {
            throw new OrderValidationException("Sorry, we do not currently provide flooring in that state.");
        }
    }

    @Override
    public void validateProductType(String productType) throws OrderValidationException {
        if (productType == null || productType.trim().isEmpty()) {
            throw new OrderValidationException("You must select a product to place an order.");
        }
        // product must exist in the products.txt
        if (productDao.getProduct(productType) == null) {
            throw new OrderValidationException("Please choose a product from the list. ");
        }
    }

    @Override
    public void validateArea(BigDecimal area) throws OrderValidationException {
        if (area == null) {
            throw new OrderValidationException("Area cannot be empty.");
        }
        if (area.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderValidationException("Area must be greater than zero.");
        }
        if (area.compareTo(new BigDecimal("100")) < 0) {
            throw new OrderValidationException("Minimum order size is 100 sq ft.");
        }
    }
}
