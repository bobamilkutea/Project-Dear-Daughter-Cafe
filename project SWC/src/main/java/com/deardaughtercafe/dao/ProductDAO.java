package com.deardaughtercafe.dao;

import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> findAll() throws SQLException {
        return query("SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id ORDER BY p.name");
    }

    public List<Product> findActive() throws SQLException {
        return query("SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id WHERE p.status = 'ACTIVE' ORDER BY p.name");
    }

    public List<Product> search(String keyword) throws SQLException {
        String sql = """
                SELECT p.*, c.name AS category_name
                FROM products p
                JOIN categories c ON c.id = p.category_id
                WHERE p.name LIKE ? OR c.name LIKE ?
                ORDER BY p.name
                """;
        List<Product> products = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            statement.setString(1, like);
            statement.setString(2, like);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(map(resultSet));
                }
            }
        }
        return products;
    }

    public Product findById(int id) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id WHERE p.id = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public Product findByIdForUpdate(Connection connection, int id) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id WHERE p.id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public void insert(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, category_id, price, stock_quantity, minimum_stock, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindCommon(statement, product);
            statement.executeUpdate();
        }
    }

    public void update(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, category_id = ?, price = ?, stock_quantity = ?, minimum_stock = ?, status = ? WHERE id = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindCommon(statement, product);
            statement.setInt(7, product.getId());
            statement.executeUpdate();
        }
    }

    public void updateStock(Connection connection, int productId, int newStock) throws SQLException {
        String sql = "UPDATE products SET stock_quantity = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newStock);
            statement.setInt(2, productId);
            statement.executeUpdate();
        }
    }

    public int countAll() throws SQLException {
        return scalar("SELECT COUNT(*) FROM products");
    }

    public int countLowStock() throws SQLException {
        return scalar("SELECT COUNT(*) FROM products WHERE stock_quantity > 0 AND stock_quantity <= minimum_stock");
    }

    public int countOutOfStock() throws SQLException {
        return scalar("SELECT COUNT(*) FROM products WHERE stock_quantity = 0");
    }

    public List<Product> findLowStock() throws SQLException {
        return query("""
                SELECT p.*, c.name AS category_name
                FROM products p
                JOIN categories c ON c.id = p.category_id
                WHERE p.stock_quantity > 0 AND p.stock_quantity <= p.minimum_stock
                ORDER BY p.stock_quantity
                """);
    }

    public List<Product> findOutOfStock() throws SQLException {
        return query("""
                SELECT p.*, c.name AS category_name
                FROM products p
                JOIN categories c ON c.id = p.category_id
                WHERE p.stock_quantity = 0
                ORDER BY p.name
                """);
    }

    private void bindCommon(PreparedStatement statement, Product product) throws SQLException {
        statement.setString(1, product.getName());
        statement.setInt(2, product.getCategoryId());
        statement.setBigDecimal(3, product.getPrice());
        statement.setInt(4, product.getStockQuantity());
        statement.setInt(5, product.getMinimumStock());
        statement.setString(6, product.getStatus());
    }

    private List<Product> query(String sql) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(map(resultSet));
            }
        }
        return products;
    }

    private int scalar(String sql) throws SQLException {
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    private Product map(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setId(resultSet.getInt("id"));
        product.setName(resultSet.getString("name"));
        product.setCategoryId(resultSet.getInt("category_id"));
        product.setCategoryName(resultSet.getString("category_name"));
        product.setPrice(resultSet.getBigDecimal("price"));
        product.setStockQuantity(resultSet.getInt("stock_quantity"));
        product.setMinimumStock(resultSet.getInt("minimum_stock"));
        product.setStatus(resultSet.getString("status"));
        Timestamp created = resultSet.getTimestamp("created_at");
        if (created != null) {
            product.setCreatedAt(created.toLocalDateTime());
        }
        return product;
    }
}
