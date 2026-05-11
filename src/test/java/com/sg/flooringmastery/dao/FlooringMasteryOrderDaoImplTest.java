package com.sg.flooringmastery.dao;

import com.sg.flooringmastery.dto.Order;
import org.junit.jupiter.api.*;

import java.io.FileWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class FlooringMasteryOrderDaoImplTest {

    FlooringMasteryOrderDao testDao;

    public FlooringMasteryOrderDaoImplTest() {

    }

    @BeforeEach
    public void setUp() throws Exception {

        // Clears test file before every test
        String testFile = "testorderdao.txt";
        new FileWriter(testFile);

        testDao = new FlooringMasteryOrderDaoImpl();
    }

    @Test
    public void testAddGetOrder() throws Exception {

        LocalDate testDate = LocalDate.of(2026, 5, 8);

        Order order = new Order();

        order.setOrderNumber(1);
        order.setCustomerName("Ibrahim");
        order.setState("TX");
        order.setTaxRate(new BigDecimal("4.45"));
        order.setProductType("Wood");
        order.setArea(new BigDecimal("100"));
        order.setCostPerSquareFoot(new BigDecimal("5.15"));
        order.setLaborCostPerSquareFoot(new BigDecimal("4.75"));
        order.setMaterialCost(new BigDecimal("515.00"));
        order.setLaborCost(new BigDecimal("475.00"));
        order.setTax(new BigDecimal("44.06"));
        order.setTotal(new BigDecimal("1034.06"));
        order.setOrderDate(testDate);

        // ACT
        testDao.addOrder(testDate, order);

        // ASSERT
        Optional<Order> fromDao = testDao.getOrder(testDate, 1);

        assertTrue(fromDao.isPresent());

        assertEquals(order.getCustomerName(), fromDao.get().getCustomerName());

        assertEquals(order.getState(), fromDao.get().getState());

        assertEquals(order.getProductType(), fromDao.get().getProductType());

        assertEquals(order.getArea(), fromDao.get().getArea());
    }

    @Test
    public void testRemoveOrder() throws Exception {

        LocalDate testDate = LocalDate.of(2026, 5, 8);

        Order order = new Order();

        order.setOrderNumber(1);
        order.setCustomerName("Ibrahim");
        order.setOrderDate(testDate);

        testDao.addOrder(testDate, order);

        // ACT
        testDao.removeOrder(testDate, 1);

        // ASSERT
        Optional<Order> fromDao = testDao.getOrder(testDate, 1);

        assertFalse(fromDao.isPresent());
    }

    @Test
    public void testUpdateOrder() throws Exception {

        LocalDate testDate = LocalDate.of(2026, 5, 8);

        Order order = new Order();

        order.setOrderNumber(1);
        order.setCustomerName("Ibrahim");
        order.setOrderDate(testDate);

        testDao.addOrder(testDate, order);

        // UPDATE
        order.setCustomerName("Updated Name");

        testDao.updateOrder(testDate, order);

        // ASSERT
        Optional<Order> fromDao = testDao.getOrder(testDate, 1);

        assertTrue(fromDao.isPresent());

        assertEquals("Updated Name", fromDao.get().getCustomerName());
    }

    @Test
    public void testGetOrdersForDay() throws Exception {

        LocalDate testDate = LocalDate.of(2026, 5, 8);

        Order order1 = new Order();
        order1.setOrderNumber(1);
        order1.setCustomerName("Customer One");
        order1.setOrderDate(testDate);

        Order order2 = new Order();
        order2.setOrderNumber(2);
        order2.setCustomerName("Customer Two");
        order2.setOrderDate(testDate);

        testDao.addOrder(testDate, order1);
        testDao.addOrder(testDate, order2);

        // ACT
        Map<Integer, Order> orders = testDao.getOrdersForDay(testDate);

        // ASSERT
        assertEquals(2, orders.size());

        assertTrue(orders.containsKey(1));
        assertTrue(orders.containsKey(2));
    }

    @Test
    public void testGetNextOrderNumber() throws Exception {

        LocalDate testDate = LocalDate.of(2026, 5, 8);

        Order order1 = new Order();
        order1.setOrderNumber(1);
        order1.setOrderDate(testDate);

        Order order2 = new Order();
        order2.setOrderNumber(2);
        order2.setOrderDate(testDate);

        testDao.addOrder(testDate, order1);
        testDao.addOrder(testDate, order2);

        // ACT
        int nextOrderNumber =
                testDao.getNextOrderNumber(testDate);

        // ASSERT
        assertEquals(3, nextOrderNumber);
    }
}