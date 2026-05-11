package com.sg.flooringmastery.service;

import com.sg.flooringmastery.dao.FlooringMasteryOrderDao;
import com.sg.flooringmastery.dao.FlooringMasteryOrderDaoImpl;
import com.sg.flooringmastery.dao.FlooringMasteryProductDao;
import com.sg.flooringmastery.dao.FlooringMasteryProductDaoImpl;
import com.sg.flooringmastery.dao.FlooringMasteryTaxDao;
import com.sg.flooringmastery.dao.FlooringMasteryTaxDaoImpl;
import com.sg.flooringmastery.dto.Order;
import com.sg.flooringmastery.dto.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.FileWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class FlooringMasteryServiceLayerTest {

    FlooringMasteryServiceLayer service;

    @BeforeEach
    public void setUp() throws Exception {

        // Clear test file
        String testFile = "testorderdao.txt";
        new FileWriter(testFile);

        FlooringMasteryOrderDao orderDao = new FlooringMasteryOrderDaoImpl();

        FlooringMasteryProductDao productDao = new FlooringMasteryProductDaoImpl();

        FlooringMasteryTaxDao taxDao = new FlooringMasteryTaxDaoImpl();

        service = new FlooringMasteryServiceLayerImpl(
                orderDao,
                productDao,
                taxDao
        );
    }

    @Test
    public void testCalculateOrder() throws Exception {

        LocalDate testDate = LocalDate.now().plusDays(1);

        // ACT
        Order order = service.calculateOrder(
                "Elena",
                testDate,
                "TX",
                "Wood",
                new BigDecimal("100")
        );

        // ASSERT
        assertNotNull(order);
        assertEquals("Elena", order.getCustomerName());
        assertEquals("TX", order.getState());
        assertEquals("Wood", order.getProductType());
        assertEquals(new BigDecimal("100"), order.getArea());
        assertEquals(new BigDecimal("5.15"), order.getCostPerSquareFoot());
        assertEquals(new BigDecimal("4.75"), order.getLaborCostPerSquareFoot());
        assertEquals(new BigDecimal("515.00"), order.getMaterialCost());
        assertEquals(new BigDecimal("475.00"), order.getLaborCost());
        assertEquals(new BigDecimal("44.06"), order.getTax());
        assertEquals(new BigDecimal("1034.06"), order.getTotal());
    }

    @Test
    public void testAddGetOrder() throws Exception {

        LocalDate testDate = LocalDate.now().plusDays(1);

        Order order = service.calculateOrder(
                "Ibrahim",
                testDate,
                "TX",
                "Wood",
                new BigDecimal("100")
        );

        // ACT
        service.addOrder(order);

        Optional<Order> fromService =
                service.getOrder(testDate, order.getOrderNumber());

        // ASSERT
        assertTrue(fromService.isPresent());

        assertEquals(order.getCustomerName(),
                fromService.get().getCustomerName());
    }

    @Test
    public void testGetOrdersForDay() throws Exception {

        LocalDate testDate = LocalDate.now().plusDays(1);

        Order order1 = service.calculateOrder(
                "Customer One",
                testDate,
                "TX",
                "Wood",
                new BigDecimal("100")
        );
        service.addOrder(order1);

        Order order2 = service.calculateOrder(
                "Customer Two",
                testDate,
                "TX",
                "Wood",
                new BigDecimal("200")
        );
        service.addOrder(order2);


        // ACT
        List<Order> orders =
                service.getOrdersForDay(testDate);

        // ASSERT
        assertEquals(2, orders.size());
    }

    @Test
    public void testEditOrder() throws Exception {

        LocalDate testDate = LocalDate.now().plusDays(1);

        Order order = service.calculateOrder(
                "Ibrahim",
                testDate,
                "TX",
                "Wood",
                new BigDecimal("100")
        );

        service.addOrder(order);

        // EDIT
        order.setCustomerName("Updated Name");
        order.setArea(new BigDecimal("200"));

        service.editOrder(testDate, order);

        // ASSERT
        Optional<Order> editedOrder = service.getOrder(testDate, order.getOrderNumber());
        assertTrue(editedOrder.isPresent());
        assertEquals("Updated Name", editedOrder.get().getCustomerName());
        assertEquals(new BigDecimal("200"), editedOrder.get().getArea());
        assertEquals(new BigDecimal("1030.00"), editedOrder.get().getMaterialCost());
        assertEquals(new BigDecimal("950.00"), editedOrder.get().getLaborCost());
    }

    @Test
    public void testRemoveOrder() throws Exception {

        LocalDate testDate = LocalDate.now().plusDays(1);

        Order order = service.calculateOrder(
                "Ibrahim",
                testDate,
                "TX",
                "Wood",
                new BigDecimal("100")
        );

        service.addOrder(order);

        // ACT
        service.removeOrder(testDate, order.getOrderNumber());

        // ASSERT
        Optional<Order> removedOrder = service.getOrder(testDate, order.getOrderNumber());

        assertFalse(removedOrder.isPresent());
    }

    @Test
    public void testGetNextOrderNumber() throws Exception {

        LocalDate testDate = LocalDate.now().plusDays(1);

        Order order1 = service.calculateOrder(
                "Customer One",
                testDate,
                "TX",
                "Wood",
                new BigDecimal("100")
        );

        Order order2 = service.calculateOrder(
                "Customer Two",
                testDate,
                "TX",
                "Wood",
                new BigDecimal("200")
        );

        service.addOrder(order1);
        service.addOrder(order2);

        // ACT
        int nextOrderNumber = service.getNextOrderNumber(testDate);

        // ASSERT
        assertEquals(3, nextOrderNumber);
    }

    @Test
    public void testGetAllProducts() throws Exception {

        // ACT
        List<Product> products = service.getAllProducts();

        // ASSERT
        assertNotNull(products);

        assertFalse(products.isEmpty());
    }

    @Test
    public void testValidateDateValid() {
        assertDoesNotThrow(() -> service.validateDate(LocalDate.now().plusDays(1)));
    }

    @Test
    public void testValidateDateNull() {

        assertThrows(OrderValidationException.class, () -> service.validateDate(null));
    }

    @Test
    public void testValidateDatePast() {

        assertThrows(OrderValidationException.class, () -> service.validateDate(LocalDate.now().minusDays(1)));
    }

    @Test
    public void testValidateCustomerNameValid() {

        assertDoesNotThrow(() -> service.validateCustomerName("Ibrahim H."));
    }

    @Test
    public void testValidateCustomerNameBlank() {

        assertThrows(OrderValidationException.class, () -> service.validateCustomerName(""));
    }

    @Test
    public void testValidateCustomerNameInvalidCharacters() {

        assertThrows(OrderValidationException.class, () -> service.validateCustomerName("Ibrahim@123"));
    }

    @Test
    public void testValidateStateValid() {

        assertDoesNotThrow(() -> service.validateState("TX"));
    }

    @Test
    public void testValidateStateInvalid() {

        assertThrows(OrderValidationException.class, () -> service.validateState("ZZ"));
    }

    @Test
    public void testValidateProductTypeValid() {

        assertDoesNotThrow(() -> service.validateProductType("Wood"));
    }

    @Test
    public void testValidateProductTypeInvalid() {

        assertThrows(OrderValidationException.class, () -> service.validateProductType("InvalidProduct"));
    }

    @Test
    public void testValidateAreaValid() {

        assertDoesNotThrow(() -> service.validateArea(new BigDecimal("100")));
    }

    @Test
    public void testValidateAreaNull() {

        assertThrows(OrderValidationException.class, () -> service.validateArea(null));
    }

    @Test
    public void testValidateAreaLessThanMinimum() {

        assertThrows(OrderValidationException.class, () -> service.validateArea(new BigDecimal("99")));
    }

    @Test
    public void testValidateAreaNegative() {

        assertThrows(OrderValidationException.class, () -> service.validateArea(new BigDecimal("-5")));
    }
}