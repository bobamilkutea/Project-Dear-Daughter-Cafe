package com.deardaughtercafe.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseUtil {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = DatabaseUtil.class.getResourceAsStream("/com/deardaughtercafe/config/db.properties")) {
            if (input == null) {
                throw new IllegalStateException("Database configuration file was not found.");
            }
            PROPERTIES.load(input);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    private DatabaseUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPERTIES.getProperty("db.url"),
                PROPERTIES.getProperty("db.user"),
                PROPERTIES.getProperty("db.password", "")
        );
    }
}
