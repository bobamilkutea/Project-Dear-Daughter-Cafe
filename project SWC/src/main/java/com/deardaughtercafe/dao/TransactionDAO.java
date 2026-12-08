package com.deardaughtercafe.dao;

import com.deardaughtercafe.model.DailySales;
import com.deardaughtercafe.model.ProductSales;
import com.deardaughtercafe.model.Transaction;
import com.deardaughtercafe.model.TransactionItem;
import com.deardaughtercafe.util.DatabaseUtil;
import com.deardaughtercafe.util.FormatUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public String nextTransactionNumber(Connection connection) throws SQLException {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM transactions";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            int next = 1;
            if (resultSet.next()) {
                next = resultSet.getInt(1);
            }
            return FormatUtil.transactionNumber(next);
        }
    }

    public int insert(Connection connection, Transaction transaction) throws SQLException {
        String sql = """
                INSERT INTO transactions (transaction_number, user_id, subtotal, discount, total, payment_method, status, transaction_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, transaction.getTransactionNumber());
            statement.setInt(2, transaction.getUserId());
            statement.setBigDecimal(3, transaction.getSubtotal());
            statement.setBigDecimal(4, transaction.getDiscount());
            statement.setBigDecimal(5, transaction.getTotal());
            statement.setString(6, transaction.getPaymentMethod());
            statement.setString(7, transaction.getStatus());
            statement.setTimestamp(8, Timestamp.valueOf(transaction.getTransactionDate()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Unable to create transaction.");
    }

    public void insertItem(Connection connection, TransactionItem item) throws SQLException {
        String sql = """
                INSERT INTO transaction_items (transaction_id, product_id, quantity, unit_price, subtotal)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, item.getTransactionId());
            statement.setInt(2, item.getProductId());
            statement.setInt(3, item.getQuantity());
            statement.setBigDecimal(4, item.getUnitPrice());
            statement.setBigDecimal(5, item.getSubtotal());
            statement.executeUpdate();
        }
    }

    public List<Transaction> search(String keyword, LocalDate from, LocalDate to, String paymentMethod) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT t.*, u.name AS cashier_name
                FROM transactions t
                JOIN users u ON u.id = t.user_id
                WHERE 1 = 1
                """);
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (t.transaction_number LIKE ? OR u.name LIKE ?) ");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (from != null) {
            sql.append(" AND DATE(t.transaction_date) >= ? ");
            params.add(from);
        }
        if (to != null) {
            sql.append(" AND DATE(t.transaction_date) <= ? ");
            params.add(to);
        }
        if (paymentMethod != null && !paymentMethod.isBlank() && !"ALL".equals(paymentMethod)) {
            sql.append(" AND t.payment_method = ? ");
            params.add(paymentMethod);
        }
        sql.append(" ORDER BY t.transaction_date DESC");

        List<Transaction> transactions = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object value = params.get(i);
                if (value instanceof LocalDate date) {
                    statement.setDate(i + 1, java.sql.Date.valueOf(date));
                } else {
                    statement.setString(i + 1, value.toString());
                }
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(map(resultSet));
                }
            }
        }
        return transactions;
    }

    public List<TransactionItem> findItems(int transactionId) throws SQLException {
        List<TransactionItem> items = new ArrayList<>();
        String sql = """
                SELECT ti.*, p.name AS product_name
                FROM transaction_items ti
                JOIN products p ON p.id = ti.product_id
                WHERE ti.transaction_id = ?
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, transactionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    TransactionItem item = new TransactionItem();
                    item.setId(resultSet.getInt("id"));
                    item.setTransactionId(resultSet.getInt("transaction_id"));
                    item.setProductId(resultSet.getInt("product_id"));
                    item.setProductName(resultSet.getString("product_name"));
                    item.setQuantity(resultSet.getInt("quantity"));
                    item.setUnitPrice(resultSet.getBigDecimal("unit_price"));
                    item.setSubtotal(resultSet.getBigDecimal("subtotal"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    public List<Transaction> findRecent(int limit) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = """
                SELECT t.*, u.name AS cashier_name
                FROM transactions t
                JOIN users u ON u.id = t.user_id
                ORDER BY t.transaction_date DESC
                LIMIT ?
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(map(resultSet));
                }
            }
        }
        return transactions;
    }

    public BigDecimal todaySales() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM transactions WHERE DATE(transaction_date) = CURDATE() AND status = 'COMPLETED'";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public int todayCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE DATE(transaction_date) = CURDATE() AND status = 'COMPLETED'";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    public List<DailySales> salesByDay(LocalDate from, LocalDate to) throws SQLException {
        List<DailySales> rows = new ArrayList<>();
        String sql = """
                SELECT DATE(transaction_date) AS sale_date, COALESCE(SUM(total), 0) AS total, COUNT(*) AS txn_count
                FROM transactions
                WHERE status = 'COMPLETED' AND DATE(transaction_date) BETWEEN ? AND ?
                GROUP BY DATE(transaction_date)
                ORDER BY sale_date
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(from));
            statement.setDate(2, java.sql.Date.valueOf(to));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(new DailySales(
                            resultSet.getDate("sale_date").toLocalDate(),
                            resultSet.getBigDecimal("total"),
                            resultSet.getInt("txn_count")
                    ));
                }
            }
        }
        return rows;
    }

    public List<ProductSales> bestSellers(LocalDate from, LocalDate to, int limit) throws SQLException {
        List<ProductSales> rows = new ArrayList<>();
        String sql = """
                SELECT p.name, SUM(ti.quantity) AS qty, SUM(ti.subtotal) AS revenue
                FROM transaction_items ti
                JOIN transactions t ON t.id = ti.transaction_id
                JOIN products p ON p.id = ti.product_id
                WHERE t.status = 'COMPLETED' AND DATE(t.transaction_date) BETWEEN ? AND ?
                GROUP BY p.name
                ORDER BY qty DESC
                LIMIT ?
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(from));
            statement.setDate(2, java.sql.Date.valueOf(to));
            statement.setInt(3, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(new ProductSales(
                            resultSet.getString("name"),
                            resultSet.getInt("qty"),
                            resultSet.getBigDecimal("revenue")
                    ));
                }
            }
        }
        return rows;
    }

    public List<ProductSales> salesByCategory(LocalDate from, LocalDate to) throws SQLException {
        List<ProductSales> rows = new ArrayList<>();
        String sql = """
                SELECT c.name, SUM(ti.quantity) AS qty, SUM(ti.subtotal) AS revenue
                FROM transaction_items ti
                JOIN transactions t ON t.id = ti.transaction_id
                JOIN products p ON p.id = ti.product_id
                JOIN categories c ON c.id = p.category_id
                WHERE t.status = 'COMPLETED' AND DATE(t.transaction_date) BETWEEN ? AND ?
                GROUP BY c.name
                ORDER BY revenue DESC
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(from));
            statement.setDate(2, java.sql.Date.valueOf(to));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(new ProductSales(
                            resultSet.getString("name"),
                            resultSet.getInt("qty"),
                            resultSet.getBigDecimal("revenue")
                    ));
                }
            }
        }
        return rows;
    }

    public BigDecimal totalSales(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM transactions WHERE status = 'COMPLETED' AND DATE(transaction_date) BETWEEN ? AND ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(from));
            statement.setDate(2, java.sql.Date.valueOf(to));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal(1);
                }
            }
        }
        return BigDecimal.ZERO;
    }

    public int countSales(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE status = 'COMPLETED' AND DATE(transaction_date) BETWEEN ? AND ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(from));
            statement.setDate(2, java.sql.Date.valueOf(to));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        return 0;
    }

    private Transaction map(ResultSet resultSet) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(resultSet.getInt("id"));
        transaction.setTransactionNumber(resultSet.getString("transaction_number"));
        transaction.setUserId(resultSet.getInt("user_id"));
        transaction.setCashierName(resultSet.getString("cashier_name"));
        transaction.setSubtotal(resultSet.getBigDecimal("subtotal"));
        transaction.setDiscount(resultSet.getBigDecimal("discount"));
        transaction.setTotal(resultSet.getBigDecimal("total"));
        transaction.setPaymentMethod(resultSet.getString("payment_method"));
        transaction.setStatus(resultSet.getString("status"));
        Timestamp timestamp = resultSet.getTimestamp("transaction_date");
        if (timestamp != null) {
            transaction.setTransactionDate(timestamp.toLocalDateTime());
        } else {
            transaction.setTransactionDate(LocalDateTime.now());
        }
        return transaction;
    }
}
