package com.sg.flooringmastery.dao;

import com.sg.flooringmastery.dto.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlooringMasteryProductDaoImplTest {

    FlooringMasteryProductDao testDao;

    public FlooringMasteryProductDaoImplTest() {

    }

    @BeforeEach
    public void setUp() throws Exception {

        testDao = new FlooringMasteryProductDaoImpl();
    }

    @Test
    public void testGetProduct() throws Exception {

        // ACT
        Product product = testDao.getProduct("Wood");

        // ASSERT
        assertNotNull(product);

        assertEquals("Wood", product.getProductType());

        assertEquals(new BigDecimal("5.15"), product.getCostPerSquareFoot());

        assertEquals(new BigDecimal("4.75"), product.getLaborCostPerSquareFoot());
    }

    @Test
    public void testGetProductCaseInsensitive() throws Exception {

        // ACT
        Product product = testDao.getProduct("wood");

        // ASSERT
        assertNotNull(product);

        assertEquals("Wood", product.getProductType());
    }

    @Test
    public void testGetProductDoesNotExist() throws Exception {

        // ACT
        Product product = testDao.getProduct("InvalidProduct");

        // ASSERT
        assertNull(product);
    }

    @Test
    public void testGetProductNullInput() throws Exception {

        // ACT
        Product product = testDao.getProduct(null);

        // ASSERT
        assertNull(product);
    }

    @Test
    public void testGetAllProducts() throws Exception {

        // ACT
        List<Product> products = testDao.getAllProducts();

        // ASSERT
        assertNotNull(products);

        assertFalse(products.isEmpty());
    }

    @Test
    public void testGetAllProductsContainsWood() throws Exception {

        // ACT
        List<Product> products = testDao.getAllProducts();

        // ASSERT
        boolean found = false;

        for (Product currentProduct : products) {

            if (currentProduct.getProductType().equals("Wood")) {
                found = true;

                assertEquals(new BigDecimal("5.15"), currentProduct.getCostPerSquareFoot());

                assertEquals(new BigDecimal("4.75"), currentProduct.getLaborCostPerSquareFoot());
            }
        }

        assertTrue(found);
    }
}

