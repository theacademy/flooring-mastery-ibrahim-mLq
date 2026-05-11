package com.sg.flooringmastery.dao;

import com.sg.flooringmastery.dto.Product;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlooringMasteryProductDaoImpl implements FlooringMasteryProductDao {

    private static final String DELIMITER = "::";
    private static final String PRODUCT_FILE = "Data/Products/products.txt";

    private final Map<String, Product> allProducts = new HashMap<>();

    public FlooringMasteryProductDaoImpl() {
        loadProducts();
    }

    private void loadProducts() {
        try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCT_FILE))) {
            // skip header line
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(DELIMITER);
                if (parts.length < 3) continue;

                Product product = new Product();
                product.setProductType(parts[0].trim());
                product.setCostPerSquareFoot(new BigDecimal(parts[1].trim()));
                product.setLaborCostPerSquareFoot(new BigDecimal(parts[2].trim()));

                allProducts.put(product.getProductType().toUpperCase(), product);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load products file: " + e.getMessage());
        }
    }

    @Override
    public Product getProduct(String productType) {
        if (productType == null) return null;
        return allProducts.get(productType.trim().toUpperCase());
    }

    @Override
    public List<Product> getAllProducts() {
        return new ArrayList<>(allProducts.values());
    }
}