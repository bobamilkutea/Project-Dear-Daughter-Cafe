package com.deardaughtercafe.service;

import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.dao.TransactionDAO;
import com.deardaughtercafe.model.DailySales;
import com.deardaughtercafe.model.ProductSales;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReportService {
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public BigDecimal totalSales(LocalDate from, LocalDate to) throws SQLException {
        return transactionDAO.totalSales(from, to);
    }

    public int transactionCount(LocalDate from, LocalDate to) throws SQLException {
        return transactionDAO.countSales(from, to);
    }

    public BigDecimal averageTransaction(LocalDate from, LocalDate to) throws SQLException {
        int count = transactionCount(from, to);
        if (count == 0) {
            return BigDecimal.ZERO;
        }
        return totalSales(from, to).divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    public List<DailySales> dailySales(LocalDate from, LocalDate to) throws SQLException {
        return transactionDAO.salesByDay(from, to);
    }

    public List<ProductSales> bestSellers(LocalDate from, LocalDate to) throws SQLException {
        return transactionDAO.bestSellers(from, to, 8);
    }

    public List<ProductSales> categorySales(LocalDate from, LocalDate to) throws SQLException {
        return transactionDAO.salesByCategory(from, to);
    }

    public int productCount() throws SQLException {
        return productDAO.countAll();
    }

    public int lowStockCount() throws SQLException {
        return productDAO.countLowStock();
    }

    public int outOfStockCount() throws SQLException {
        return productDAO.countOutOfStock();
    }
}
