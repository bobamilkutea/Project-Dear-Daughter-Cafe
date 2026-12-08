package com.deardaughtercafe.model;

import java.time.LocalDateTime;

public class User {
    private int id;
    private String name;
    private String username;
    private String password;
    private String role;
    private String status;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(int id, String name, String username, String role, String status) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.role = role;
        this.status = status;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public boolean isManager() {
        return "MANAGER".equalsIgnoreCase(role);
    }

    public boolean isCashier() {
        return "CASHIER".equalsIgnoreCase(role);
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    public boolean canManageUsers() {
        return isAdmin();
    }

    public boolean canManageCatalog() {
        return isAdmin() || isManager();
    }

    public boolean canViewReports() {
        return isAdmin() || isManager();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
