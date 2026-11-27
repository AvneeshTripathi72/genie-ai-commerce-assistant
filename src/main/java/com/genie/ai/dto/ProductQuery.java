package com.genie.ai.dto;

/**
 * Parsed e-commerce search parameters extracted from a user's natural-language query.
 */
public class ProductQuery {

    private final String category;
    private final double maxPrice;

    public ProductQuery(String category, double maxPrice) {
        this.category = category;
        this.maxPrice = maxPrice;
    }

    public String getCategory() {
        return category;
    }

    public double getMaxPrice() {
        return maxPrice;
    }
}
