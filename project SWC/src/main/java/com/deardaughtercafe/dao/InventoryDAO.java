package com.deardaughtercafe.dao;

import com.deardaughtercafe.model.InventoryMovement;
import com.deardaughtercafe.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    public void insertMovement(Connection connection, InventoryMovement movement) throws SQLException {
        String sql = """
                INSERT INTO inventory_movements (product_id, movement_type, quantity, previous_stock, new_stock, reference_id, user_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movement.getProductId());
            statement.setString(2, movement.getMovementType());
            statement.setInt(3, movement.getQuantity());
            statement.setInt(4, movement.getPreviousStock());
            statement.setInt(5, movement.getNewStock());
            if (movement.getReferenceId() == null) {
                statement.setNull(6, java.sql.Types.INTEGER);
            } else {
                statement.setInt(6, movement.getReferenceId());
            }
            statement.setInt(7, movement.getUserId());
            statement.executeUpdate();
        }
    }

    public List<InventoryMovement> findRecent(int limit) throws SQLException {
        List<InventoryMovement> movements = new ArrayList<>();
        String sql = """
                SELECT m.*, p.name AS product_name, u.name AS user_name
                FROM inventory_movements m
                JOIN products p ON p.id = m.product_id
                JOIN users u ON u.id = m.user_id
                ORDER BY m.created_at DESC
                LIMIT ?
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movements.add(map(resultSet));
                }
            }
        }
        return movements;
    }

    private InventoryMovement map(ResultSet resultSet) throws SQLException {
        InventoryMovement movement = new InventoryMovement();
        movement.setId(resultSet.getInt("id"));
        movement.setProductId(resultSet.getInt("product_id"));
        movement.setProductName(resultSet.getString("product_name"));
        movement.setMovementType(resultSet.getString("movement_type"));
        movement.setQuantity(resultSet.getInt("quantity"));
        movement.setPreviousStock(resultSet.getInt("previous_stock"));
        movement.setNewStock(resultSet.getInt("new_stock"));
        int reference = resultSet.getInt("reference_id");
        movement.setReferenceId(resultSet.wasNull() ? null : reference);
        movement.setUserId(resultSet.getInt("user_id"));
        movement.setUserName(resultSet.getString("user_name"));
        Timestamp created = resultSet.getTimestamp("created_at");
        if (created != null) {
            movement.setCreatedAt(created.toLocalDateTime());
        }
        return movement;
    }
}
