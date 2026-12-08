package com.deardaughtercafe.dao;

import com.deardaughtercafe.model.StockIn;
import com.deardaughtercafe.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class StockInDAO {

    public int insert(Connection connection, StockIn stockIn) throws SQLException {
        String sql = """
                INSERT INTO stock_in (product_id, quantity, purchase_cost, supplier_id, notes, user_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, stockIn.getProductId());
            statement.setInt(2, stockIn.getQuantity());
            if (stockIn.getPurchaseCost() == null) {
                statement.setNull(3, java.sql.Types.DECIMAL);
            } else {
                statement.setBigDecimal(3, stockIn.getPurchaseCost());
            }
            if (stockIn.getSupplierId() == null) {
                statement.setNull(4, java.sql.Types.INTEGER);
            } else {
                statement.setInt(4, stockIn.getSupplierId());
            }
            statement.setString(5, stockIn.getNotes());
            statement.setInt(6, stockIn.getUserId());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Unable to save stock-in record.");
    }

    public List<StockIn> findRecent(int limit) throws SQLException {
        List<StockIn> records = new ArrayList<>();
        String sql = """
                SELECT s.*, p.name AS product_name, u.name AS user_name, sp.name AS supplier_name
                FROM stock_in s
                JOIN products p ON p.id = s.product_id
                JOIN users u ON u.id = s.user_id
                LEFT JOIN suppliers sp ON sp.id = s.supplier_id
                ORDER BY s.created_at DESC
                LIMIT ?
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    records.add(map(resultSet));
                }
            }
        }
        return records;
    }

    private StockIn map(ResultSet resultSet) throws SQLException {
        StockIn stockIn = new StockIn();
        stockIn.setId(resultSet.getInt("id"));
        stockIn.setProductId(resultSet.getInt("product_id"));
        stockIn.setProductName(resultSet.getString("product_name"));
        stockIn.setQuantity(resultSet.getInt("quantity"));
        stockIn.setPurchaseCost(resultSet.getBigDecimal("purchase_cost"));
        int supplierId = resultSet.getInt("supplier_id");
        stockIn.setSupplierId(resultSet.wasNull() ? null : supplierId);
        stockIn.setSupplierName(resultSet.getString("supplier_name"));
        stockIn.setNotes(resultSet.getString("notes"));
        stockIn.setUserId(resultSet.getInt("user_id"));
        stockIn.setUserName(resultSet.getString("user_name"));
        Timestamp created = resultSet.getTimestamp("created_at");
        if (created != null) {
            stockIn.setCreatedAt(created.toLocalDateTime());
        }
        return stockIn;
    }
}
