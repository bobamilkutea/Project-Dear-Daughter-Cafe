package com.deardaughtercafe;

import com.deardaughtercafe.model.CartItem;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.model.User;
import com.deardaughtercafe.util.FormatUtil;
import com.deardaughtercafe.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ServiceLogicTest {

    @Test
    public void testProductStockStatus() {
        Product p = new Product();
        p.setName("Cappuccino");
        p.setMinimumStock(3);

        // Out of stock
        p.setStockQuantity(0);
        assertEquals("OUT OF STOCK", p.getStockStatus());

        // Low stock (equal or below min)
        p.setStockQuantity(3);
        assertEquals("LOW STOCK", p.getStockStatus());

        p.setStockQuantity(2);
        assertEquals("LOW STOCK", p.getStockStatus());

        // In stock
        p.setStockQuantity(5);
        assertEquals("IN STOCK", p.getStockStatus());
    }

    @Test
    public void testPasswordHashing() {
        String raw = "admin123";
        String hashed = PasswordUtil.hash(raw);
        assertNotNull(hashed);
        assertTrue(PasswordUtil.matches("admin123", hashed));
        assertFalse(PasswordUtil.matches("wrongpassword", hashed));
    }

    @Test
    public void testUserRoles() {
        User admin = new User(1, "Aina", "admin", "ADMIN", "ACTIVE");
        assertTrue(admin.isAdmin());
        assertTrue(admin.canManageUsers());
        assertTrue(admin.canManageCatalog());
        assertTrue(admin.canViewReports());

        User manager = new User(2, "Maya", "manager", "MANAGER", "ACTIVE");
        assertTrue(manager.isManager());
        assertFalse(manager.canManageUsers());
        assertTrue(manager.canManageCatalog());
        assertTrue(manager.canViewReports());

        User cashier = new User(3, "Sarah", "cashier", "CASHIER", "ACTIVE");
        assertTrue(cashier.isCashier());
        assertFalse(cashier.canManageUsers());
        assertFalse(cashier.canManageCatalog());
        assertFalse(cashier.canViewReports());
    }

    @Test
    public void testFormatUtil() {
        assertEquals("RM 8.00", FormatUtil.money(new BigDecimal("8.00")));
        assertEquals("RM 1,245.50", FormatUtil.money(new BigDecimal("1245.50")));
        assertEquals("TXN00001", FormatUtil.transactionNumber(1));
        assertEquals("TXN00086", FormatUtil.transactionNumber(86));
    }

    @Test
    public void testCartItemCalculations() {
        Product p = new Product();
        p.setName("Iced Latte");
        p.setPrice(new BigDecimal("9.00"));

        CartItem item = new CartItem(p, 3);
        assertEquals(new BigDecimal("27.00"), item.getLineTotal());
    }

    private void assertNotNull(Object obj) {
        org.junit.jupiter.api.Assertions.assertNotNull(obj);
    }
}
