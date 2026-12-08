package com.deardaughtercafe.service;

import com.deardaughtercafe.dao.InventoryDAO;
import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.dao.TransactionDAO;
import com.deardaughtercafe.model.CartItem;
import com.deardaughtercafe.model.InventoryMovement;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.model.Transaction;
import com.deardaughtercafe.model.TransactionItem;
import com.deardaughtercafe.model.User;
import com.deardaughtercafe.util.DatabaseUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;

public class POSService {
    private final ProductDAO productDAO = new ProductDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public Transaction checkout(User cashier, List<CartItem> cart, BigDecimal discount, String paymentMethod) throws Exception {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Please add at least one product.");
        }
        if (discount == null) {
            discount = BigDecimal.ZERO;
        }
        if (discount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Discount cannot be negative.");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0.");
            }
            subtotal = subtotal.add(item.getLineTotal());
        }
        if (discount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed the subtotal.");
        }
        BigDecimal total = subtotal.subtract(discount);

        Connection connection = DatabaseUtil.getConnection();
        try {
            connection.setAutoCommit(false);

            for (CartItem item : cart) {
                Product locked = productDAO.findByIdForUpdate(connection, item.getProduct().getId());
                if (locked == null || !"ACTIVE".equalsIgnoreCase(locked.getStatus())) {
                    throw new IllegalArgumentException("Product is no longer available: " + item.getProductName());
                }
                if (locked.getStockQuantity() < item.getQuantity()) {
                    throw new IllegalArgumentException("Insufficient stock for " + locked.getName() + ".");
                }
            }

            Transaction transaction = new Transaction();
            transaction.setTransactionNumber(transactionDAO.nextTransactionNumber(connection));
            transaction.setUserId(cashier.getId());
            transaction.setCashierName(cashier.getName());
            transaction.setSubtotal(subtotal);
            transaction.setDiscount(discount);
            transaction.setTotal(total);
            transaction.setPaymentMethod(paymentMethod);
            transaction.setStatus("COMPLETED");
            transaction.setTransactionDate(LocalDateTime.now());
            int transactionId = transactionDAO.insert(connection, transaction);
            transaction.setId(transactionId);

            for (CartItem item : cart) {
                Product locked = productDAO.findByIdForUpdate(connection, item.getProduct().getId());
                int previous = locked.getStockQuantity();
                int newStock = previous - item.getQuantity();
                productDAO.updateStock(connection, locked.getId(), newStock);

                TransactionItem line = new TransactionItem();
                line.setTransactionId(transactionId);
                line.setProductId(locked.getId());
                line.setProductName(locked.getName());
                line.setQuantity(item.getQuantity());
                line.setUnitPrice(locked.getPrice());
                line.setSubtotal(item.getLineTotal());
                transactionDAO.insertItem(connection, line);
                transaction.getItems().add(line);

                InventoryMovement movement = new InventoryMovement();
                movement.setProductId(locked.getId());
                movement.setMovementType("SALE");
                movement.setQuantity(item.getQuantity());
                movement.setPreviousStock(previous);
                movement.setNewStock(newStock);
                movement.setReferenceId(transactionId);
                movement.setUserId(cashier.getId());
                inventoryDAO.insertMovement(connection, movement);
            }

            connection.commit();
            return transaction;
        } catch (Exception ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
            connection.close();
        }
    }
}
