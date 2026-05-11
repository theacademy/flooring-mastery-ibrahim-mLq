package com.sg.flooringmastery.dao;

import com.sg.flooringmastery.dto.Tax;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class FlooringMasteryTaxDaoImplTest {

    FlooringMasteryTaxDao testDao;

    public FlooringMasteryTaxDaoImplTest() {

    }

    @BeforeEach
    public void setUp() throws Exception {

        testDao = new FlooringMasteryTaxDaoImpl();
    }

    @Test
    public void testGetTax() throws Exception {

        // ACT
        Tax tax = testDao.getTax("TX");

        // ASSERT
        assertNotNull(tax);

        assertEquals("TX", tax.getStateAbbreviation());

        assertEquals("Texas", tax.getStateName());

        assertEquals(new BigDecimal("4.45"), tax.getTaxRate());
    }

    @Test
    public void testGetTaxCaseInsensitive() throws Exception {

        // ACT
        Tax tax = testDao.getTax("tx");

        // ASSERT
        assertNotNull(tax);

        assertEquals("TX", tax.getStateAbbreviation());
    }

    @Test
    public void testGetTaxDoesNotExist() throws Exception {

        // ACT
        Tax tax = testDao.getTax("ZZ");

        // ASSERT
        assertNull(tax);
    }

    @Test
    public void testGetTaxNullInput() throws Exception {

        // ACT
        Tax tax = testDao.getTax(null);

        // ASSERT
        assertNull(tax);
    }

    @Test
    public void testGetTaxWithWhitespace() throws Exception {

        // ACT
        Tax tax = testDao.getTax(" TX ");

        // ASSERT
        assertNotNull(tax);

        assertEquals("TX", tax.getStateAbbreviation());
    }
}