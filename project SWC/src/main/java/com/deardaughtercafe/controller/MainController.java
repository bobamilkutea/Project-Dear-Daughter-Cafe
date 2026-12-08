package com.deardaughtercafe.controller;

import com.deardaughtercafe.App;
import com.deardaughtercafe.model.User;
import com.deardaughtercafe.util.AlertUtil;
import com.deardaughtercafe.util.SessionManager;
import com.deardaughtercafe.util.ViewNavigator;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    private static MainController instance;

    @FXML
    private MenuBar menuBar;

    @FXML
    private Menu reportsMenu;

    @FXML
    private Label userNameLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Button navDashboard;

    @FXML
    private Button navPOS;

    @FXML
    private Button navProducts;

    @FXML
    private Button navInventory;

    @FXML
    private Button navStockIn;

    @FXML
    private Button navTransactions;

    @FXML
    private Button navSalesReport;

    @FXML
    private Button navInventoryReport;

    @FXML
    private Button navUsers;

    @FXML
    private Button navLogout;

    @FXML
    private StackPane contentArea;

    private Button currentActiveButton;
    private final Map<String, Parent> viewCache = new HashMap<>();

    public static MainController getInstance() {
        return instance;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        instance = this;
        setupUserProfile();
        applyRoleRestrictions();
        showDashboard();
    }

    private void setupUserProfile() {
        User user = SessionManager.getCurrentUser();
        if (user != null) {
            userNameLabel.setText(user.getName());
            roleLabel.setText("• " + user.getRole());
        } else {
            userNameLabel.setText("Guest");
            roleLabel.setText("• Staff");
        }
    }

    private void applyRoleRestrictions() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }

        // Cashier role has limited permissions
        if (user.isCashier()) {
            hideNav(navProducts);
            hideNav(navStockIn);
            hideNav(navSalesReport);
            hideNav(navInventoryReport);
            hideNav(navUsers);
            if (reportsMenu != null) {
                reportsMenu.setVisible(false);
            }
        } else if (user.isManager()) {
            // Manager cannot access User Management
            hideNav(navUsers);
        }
        // Admin has full access to all navigation buttons
    }

    private void hideNav(Button button) {
        if (button != null) {
            button.setVisible(false);
            button.setManaged(false);
        }
    }

    public void navigateTo(String fxmlPath, Button navButton) {
        try {
            // Load fresh or cached view
            Parent root = FXMLLoader.load(App.class.getResource(fxmlPath));
            contentArea.getChildren().setAll(root);

            // Update active styling
            if (currentActiveButton != null) {
                currentActiveButton.getStyleClass().remove("nav-button-active");
            }
            if (navButton != null) {
                if (!navButton.getStyleClass().contains("nav-button-active")) {
                    navButton.getStyleClass().add("nav-button-active");
                }
                currentActiveButton = navButton;
            }
        } catch (IOException e) {
            AlertUtil.error("Navigation Error", "Failed to load view: " + fxmlPath + "\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void showDashboard() {
        navigateTo("/com/deardaughtercafe/fxml/Dashboard.fxml", navDashboard);
    }

    @FXML
    public void showPOS() {
        navigateTo("/com/deardaughtercafe/fxml/POS.fxml", navPOS);
    }

    @FXML
    public void showProducts() {
        User user = SessionManager.getCurrentUser();
        if (user != null && user.isCashier()) {
            AlertUtil.warning("Access Denied", "Cashiers are not permitted to manage products.");
            return;
        }
        navigateTo("/com/deardaughtercafe/fxml/ProductManagement.fxml", navProducts);
    }

    @FXML
    public void showInventory() {
        navigateTo("/com/deardaughtercafe/fxml/Inventory.fxml", navInventory);
    }

    @FXML
    public void showStockIn() {
        User user = SessionManager.getCurrentUser();
        if (user != null && user.isCashier()) {
            AlertUtil.warning("Access Denied", "Cashiers are not permitted to perform stock-in.");
            return;
        }
        navigateTo("/com/deardaughtercafe/fxml/StockIn.fxml", navStockIn);
    }

    @FXML
    public void showTransactions() {
        navigateTo("/com/deardaughtercafe/fxml/TransactionHistory.fxml", navTransactions);
    }

    @FXML
    public void showSalesReport() {
        User user = SessionManager.getCurrentUser();
        if (user != null && user.isCashier()) {
            AlertUtil.warning("Access Denied", "Cashiers are not permitted to view sales reports.");
            return;
        }
        navigateTo("/com/deardaughtercafe/fxml/SalesReport.fxml", navSalesReport);
    }

    @FXML
    public void showInventoryReport() {
        User user = SessionManager.getCurrentUser();
        if (user != null && user.isCashier()) {
            AlertUtil.warning("Access Denied", "Cashiers are not permitted to view inventory reports.");
            return;
        }
        navigateTo("/com/deardaughtercafe/fxml/InventoryReport.fxml", navInventoryReport);
    }

    @FXML
    public void showUsers() {
        User user = SessionManager.getCurrentUser();
        if (user == null || !user.isAdmin()) {
            AlertUtil.warning("Access Denied", "Only administrators can access User Management.");
            return;
        }
        navigateTo("/com/deardaughtercafe/fxml/UserManagement.fxml", navUsers);
    }

    @FXML
    public void handleLogout() {
        if (AlertUtil.confirm("Confirm Logout", "Are you sure you want to log out of Dear Daughter Café?")) {
            SessionManager.clear();
            Stage stage = (Stage) contentArea.getScene().getWindow();
            ViewNavigator.showLogin(stage);
        }
    }

    @FXML
    public void handleExit() {
        if (AlertUtil.confirm("Exit Application", "Are you sure you want to exit the café system?")) {
            Platform.exit();
            System.exit(0);
        }
    }

    @FXML
    public void handleAbout() {
        AlertUtil.info("About Dear Daughter Café",
                "Dear Daughter Café — POS & Inventory Management System\n" +
                "Version 1.0.0 (University Project)\n\n" +
                "A desktop café management platform built with JavaFX, FXML, CSS, and MySQL.\n" +
                "Designed with a modern pastel pink aesthetic.");
    }
}
