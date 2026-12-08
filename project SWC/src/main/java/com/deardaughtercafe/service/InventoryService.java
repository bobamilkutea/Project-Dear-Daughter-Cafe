package com.deardaughtercafe.service;

import com.deardaughtercafe.dao.InventoryDAO;
import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.dao.StockInDAO;
import com.deardaughtercafe.model.InventoryMovement;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.model.StockIn;
import com.deardaughtercafe.model.User;
import com.deardaughtercafe.util.DatabaseUtil;

import java.sql.Connection;

public class InventoryService {
    private final ProductDAO productDAO = new ProductDAO();
    private final StockInDAO stockInDAO = new StockInDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public void restock(User user, StockIn stockIn) throws Exception {
        if (stockIn.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity added must be greater than 0.");
        }

        Connection connection = DatabaseUtil.getConnection();
        try {
            connection.setAutoCommit(false);
            Product product = productDAO.findByIdForUpdate(connection, stockIn.getProductId());
            if (product == null) {
                throw new IllegalArgumentException("Please select a product.");
            }
            int previous = product.getStockQuantity();
            int newStock = previous + stockIn.getQuantity();
            productDAO.updateStock(connection, product.getId(), newStock);

            stockIn.setUserId(user.getId());
            int stockInId = stockInDAO.insert(connection, stockIn);

            InventoryMovement movement = new InventoryMovement();
            movement.setProductId(product.getId());
            movement.setMovementType("STOCK_IN");
            movement.setQuantity(stockIn.getQuantity());
            movement.setPreviousStock(previous);
            movement.setNewStock(newStock);
            movement.setReferenceId(stockInId);
            movement.setUserId(user.getId());
            inventoryDAO.insertMovement(connection, movement);

            connection.commit();
        } catch (Exception ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
            connection.close();
        }
    }
}
