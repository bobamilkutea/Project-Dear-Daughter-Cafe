package com.deardaughtercafe.model;

import java.math.BigDecimal;

public class ProductSales {
    private String productName;
    private int quantitySold;
    private BigDecimal revenue;

    public ProductSales(String productName, int quantitySold, BigDecimal revenue) {
        this.productName = productName;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
    }

    public String getProductName() {
        return productName;
    }

    public String getName() {
        return productName;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public int getQuantity() {
        return quantitySold;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }
}
