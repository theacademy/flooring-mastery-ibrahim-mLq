package com.sg.flooringmastery.dao;

import com.sg.flooringmastery.dto.Order;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FlooringMasteryOrderDaoImpl implements FlooringMasteryOrderDao {

    // File format: Orders/Orders_MMDDYYYY.txt
    private static final String ORDERS_DIR = "Orders/";
    private static final String DELIMITER = "::";
    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("MMddyyyy");

    // Header written at the top of every order file
    private static final String HEADER = "OrderNumber::CustomerName::State::TaxRate::ProductType::" + "Area::CostPerSquareFoot::LaborCostPerSquareFoot::" + "MaterialCost::LaborCost::Tax::Total";

    // In-memory store: date -> { orderNumber -> Order }
    private final Map<LocalDate, Map<Integer, Order>> orders = new HashMap<>();

    public FlooringMasteryOrderDaoImpl() {
        loadAllOrderFiles();
    }

    // scans and loads orders and loads them into memory

    //because we write to file clean after each run, we have to make sure the file location exists
    private void loadAllOrderFiles() {
        File dir = new File(ORDERS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
            return;
        }

        File[] files = dir.listFiles(
                (d, name) -> name.startsWith("Orders_") && name.endsWith(".txt"));

        if (files == null) return;

        for (File file : files) {
            LocalDate date = parseDateFromFilename(file.getName());
            if (date == null) continue;
            loadOrderFile(file, date);
        }
    }

    //helper func to get the date from the order dir
    private LocalDate parseDateFromFilename(String filename) {
        // filename format: Orders_MMDDYYYY.txt
        try {
            String datePart = filename.replace("Orders_", "").replace(".txt", "");
            return LocalDate.parse(datePart, FILE_DATE_FORMAT);
        } catch (Exception e) {
            System.err.println("Warning: Could not parse date from filename: " + filename);
            return null;
        }
    }

    //loads all the orders from that date
    private void loadOrderFile(File file, LocalDate date) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Order order = unmarshallOrder(line, date);
                if (order != null) {
                    orders.computeIfAbsent(date, k -> new HashMap<>())
                            .put(order.getOrderNumber(), order);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read order file " + file.getName() + ": " + e.getMessage());
        }
    }


    // data (un)marshalling

    private String marshallOrder(Order order) {
        return order.getOrderNumber() + DELIMITER
                + order.getCustomerName() + DELIMITER
                + order.getState() + DELIMITER
                + order.getTaxRate() + DELIMITER
                + order.getProductType() + DELIMITER
                + order.getArea() + DELIMITER
                + order.getCostPerSquareFoot() + DELIMITER
                + order.getLaborCostPerSquareFoot() + DELIMITER
                + order.getMaterialCost() + DELIMITER
                + order.getLaborCost() + DELIMITER
                + order.getTax() + DELIMITER
                + order.getTotal();
    }

    private Order unmarshallOrder(String line, LocalDate date) {
        try {
            String[] oneLine = line.split("::");
            if (oneLine.length < 12) return null;

            Order order = new Order();
            order.setOrderNumber(Integer.parseInt(oneLine[0].trim()));
            order.setCustomerName(oneLine[1].trim());
            order.setState(oneLine[2].trim());
            order.setTaxRate(new BigDecimal(oneLine[3].trim()));
            order.setProductType(oneLine[4].trim());
            order.setArea(new BigDecimal(oneLine[5].trim()));
            order.setCostPerSquareFoot(new BigDecimal(oneLine[6].trim()));
            order.setLaborCostPerSquareFoot(new BigDecimal(oneLine[7].trim()));
            order.setMaterialCost(new BigDecimal(oneLine[8].trim()));
            order.setLaborCost(new BigDecimal(oneLine[9].trim()));
            order.setTax(new BigDecimal(oneLine[10].trim()));
            order.setTotal(new BigDecimal(oneLine[11].trim()));
            order.setOrderDate(date);
            return order;
        } catch (Exception e) {
            System.err.println("Warning: Could not parse order line: " + line);
            return null;
        }
    }

    // writes in mem data to the file, called after every mutating operation so the file stays in sync

    private void persistDateFile(LocalDate date) {
        File dir = new File(ORDERS_DIR);
        if (!dir.exists()) dir.mkdirs();

        String filename = ORDERS_DIR + "Orders_" + date.format(FILE_DATE_FORMAT) + ".txt";

        Map<Integer, Order> dayOrders = orders.getOrDefault(date, Collections.emptyMap());

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println(HEADER);
            for (Order order : dayOrders.values()) {
                writer.println(marshallOrder(order));
            }
        } catch (IOException e) {
            System.err.println("Error: Could not write order file "
                    + filename + ": " + e.getMessage());
        }
    }

    // dao interface

    @Override
    public void addOrder(LocalDate date, Order order) {
        orders.computeIfAbsent(date, k -> new HashMap<>())
                .put(order.getOrderNumber(), order);
        // stays in memory until exportAllOrderFiles()
    }

    @Override
    public Optional<Order> getOrder(LocalDate date, int orderNumber) {
        return Optional.ofNullable(
                orders.getOrDefault(date, Collections.emptyMap()).get(orderNumber)
        );
    }

    @Override
    public Map<Integer, Order> getOrdersForDay(LocalDate date) {
        return Collections.unmodifiableMap(
                orders.getOrDefault(date, Collections.emptyMap())
        );
    }

    @Override
    public void updateOrder(LocalDate date, Order order) {
        Map<Integer, Order> dayOrders = orders.get(date);
        if (dayOrders != null && dayOrders.containsKey(order.getOrderNumber())) {
            dayOrders.put(order.getOrderNumber(), order);
            // stays in memory until exportAllOrderFiles()
        }
    }

    @Override
    public void removeOrder(LocalDate date, int orderNumber) {
        Map<Integer, Order> dayOrders = orders.get(date);
        if (dayOrders != null) {
            dayOrders.remove(orderNumber);
            // stays in memory until exportAllOrderFiles()
        }
    }

    @Override
    public int getNextOrderNumber(LocalDate orderDate) {
        // Global max across all dates + 1 to ensure globally unique order numbers
        int max = 0;
        for (Map<Integer, Order> dayOrders : orders.values()) {
            for (int num : dayOrders.keySet()) {
                if (num > max) max = num;
            }
        }
        return max + 1;
    }

    @Override
    public void exportAllOrderFiles() {
        File dir = new File(ORDERS_DIR);
        if (!dir.exists()) dir.mkdirs();

        for (LocalDate date : orders.keySet()) {
            persistDateFile(date);
        }
    }

    @Override
    public Map<LocalDate, Map<Integer, Order>> getAllOrders() {
        return Collections.unmodifiableMap(orders);
    }
}
