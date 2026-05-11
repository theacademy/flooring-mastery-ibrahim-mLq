package com.sg.flooringmastery.dao;

import com.sg.flooringmastery.dto.Tax;

public interface FlooringMasteryTaxDao {
    Tax getTax(String stateAbbreviation);
}