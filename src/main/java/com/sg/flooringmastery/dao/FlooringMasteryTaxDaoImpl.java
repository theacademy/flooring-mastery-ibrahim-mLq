package com.sg.flooringmastery.dao;

import com.sg.flooringmastery.dto.Tax;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class FlooringMasteryTaxDaoImpl implements FlooringMasteryTaxDao {

    private static final String DELIMITER = "::";
    private static final String TAX_FILE = "Data/Taxes/taxes.txt";

    private final Map<String, Tax> taxes = new HashMap<>();

    public FlooringMasteryTaxDaoImpl() {
        loadTaxes();
    }

    private void loadTaxes() {
        try (BufferedReader reader = new BufferedReader(new FileReader(TAX_FILE))) {
            // skip header line
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(DELIMITER);
                if (parts.length < 3) continue;

                Tax tax = new Tax();
                tax.setStateAbbreviation(parts[0].trim());
                tax.setStateName(parts[1].trim());
                tax.setTaxRate(new BigDecimal(parts[2].trim()));

                taxes.put(tax.getStateAbbreviation().toUpperCase(), tax);
            }
        } catch (IOException e) {
            // If file not found, taxes map stays empty;
            // service layer will handle validation
            System.err.println("Warning: Could not load taxes file: " + e.getMessage());
        }
    }

    @Override
    public Tax getTax(String stateAbbreviation) {
        if (stateAbbreviation == null) return null;
        return taxes.get(stateAbbreviation.trim().toUpperCase());
    }
}