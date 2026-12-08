package com.deardaughtercafe.controller;

import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.dao.StockInDAO;
import com.deardaughtercafe.dao.SupplierDAO;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.model.StockIn;
import com.deardaughtercafe.model.Supplier;
import com.deardaughtercafe.model.User;
import com.deardaughtercafe.service.InventoryService;
import com.deardaughtercafe.util.AlertUtil;
import com.deardaughtercafe.util.FormatUtil;
import com.deardaughtercafe.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class StockInController implements Initializable {

    private static Product prefilledProduct;

    @FXML
    private ComboBox<Product> productCombo;

    @FXML
    private Label currentStockLabel;

    @FXML
    private TextField quantityField;

    @FXML
    private Label newStockLabel;

    @FXML
    private ComboBox<Supplier> supplierCombo;

    @FXML
    private TextField costField;

    @FXML
    private TextArea notesArea;

    @FXML
    private TableView<StockIn> historyTable;

    @FXML
    private TableColumn<StockIn, String> dateCol;

    @FXML
    private TableColumn<StockIn, String> productCol;

    @FXML
    private TableColumn<StockIn, Number> qtyCol;

    @FXML
    private TableColumn<StockIn, String> supplierCol;

    @FXML
    private TableColumn<StockIn, String> costCol;

    @FXML
    private TableColumn<StockIn, String> staffCol;

    @FXML
    private TableColumn<StockIn, String> notesCol;

    private final ProductDAO productDAO = new ProductDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final StockInDAO stockInDAO = new StockInDAO();
    private final InventoryService inventoryService = new InventoryService();

    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private final ObservableList<Supplier> supplierList = FXCollections.observableArrayList();
    private final ObservableList<StockIn> historyList = FXCollections.observableArrayList();

    public static void setPrefilledProduct(Product p) {
        prefilledProduct = p;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        loadSuppliers();
        loadProducts();
        loadHistory();
        setupListeners();

        if (prefilledProduct != null) {
            for (Product p : productCombo.getItems()) {
                if (p.getId() == prefilledProduct.getId()) {
                    productCombo.setValue(p);
                    break;
                }
            }
            prefilledProduct = null;
        }
    }

    private void setupTableColumns() {
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.dateTime(d.getValue().getCreatedAt())));
        productCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductName()));
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));
        supplierCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSupplierName() != null ? d.getValue().getSupplierName() : "-"));
        costCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPurchaseCost() != null ? FormatUtil.money(d.getValue().getPurchaseCost()) : "-"));
        staffCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserName()));
        notesCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNotes() != null ? d.getValue().getNotes() : ""));

        historyTable.setItems(historyList);
    }

    private void setupListeners() {
        productCombo.valueProperty().addListener((obs, oldP, newP) -> calculateNewStock());
        quantityField.textProperty().addListener((obs, oldV, newV) -> calculateNewStock());
    }

    private void calculateNewStock() {
        Product p = productCombo.getValue();
        if (p == null) {
            currentStockLabel.setText("-");
            newStockLabel.setText("-");
            return;
        }

        int current = p.getStockQuantity();
        currentStockLabel.setText(String.valueOf(current));

        String qtyText = quantityField.getText();
        if (qtyText != null && !qtyText.isBlank()) {
            try {
                int add = Integer.parseInt(qtyText.trim());
                if (add >= 0) {
                    newStockLabel.setText(String.valueOf(current + add));
                    return;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        newStockLabel.setText(String.valueOf(current));
    }

    public void loadProducts() {
        try {
            List<Product> products = productDAO.findAll();
            productList.setAll(products);
            productCombo.setItems(productList);
        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to load products: " + ex.getMessage());
        }
    }

    public void loadSuppliers() {
        try {
            List<Supplier> suppliers = supplierDAO.findActive();
            supplierList.setAll(suppliers);
            supplierCombo.setItems(supplierList);
        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to load suppliers: " + ex.getMessage());
        }
    }

    public void loadHistory() {
        try {
            List<StockIn> records = stockInDAO.findRecent(25);
            historyList.setAll(records);
        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to load stock-in history: " + ex.getMessage());
        }
    }

    @FXML
    public void handleAddStock(ActionEvent event) {
        Product selectedProduct = productCombo.getValue();
        if (selectedProduct == null) {
            AlertUtil.warning("Validation Error", "Please select a product to restock.");
            productCombo.requestFocus();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity <= 0) {
                AlertUtil.warning("Validation Error", "Quantity added must be greater than 0.");
                quantityField.requestFocus();
                return;
            }
        } catch (Exception ex) {
            AlertUtil.warning("Validation Error", "Please enter a valid whole number for quantity.");
            quantityField.requestFocus();
            return;
        }

        BigDecimal cost = null;
        String costText = costField.getText();
        if (costText != null && !costText.isBlank()) {
            try {
                cost = new BigDecimal(costText.trim());
                if (cost.compareTo(BigDecimal.ZERO) < 0) {
                    AlertUtil.warning("Validation Error", "Purchase cost cannot be negative.");
                    costField.requestFocus();
                    return;
                }
            } catch (Exception ex) {
                AlertUtil.warning("Validation Error", "Please enter a valid purchase cost.");
                costField.requestFocus();
                return;
            }
        }

        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            AlertUtil.error("Auth Error", "No active staff session. Please log in.");
            return;
        }

        Supplier selectedSupplier = supplierCombo.getValue();

        try {
            StockIn stockIn = new StockIn();
            stockIn.setProductId(selectedProduct.getId());
            stockIn.setQuantity(quantity);
            stockIn.setPurchaseCost(cost);
            stockIn.setSupplierId(selectedSupplier != null ? selectedSupplier.getId() : null);
            stockIn.setNotes(notesArea.getText() != null ? notesArea.getText().trim() : null);

            inventoryService.restock(currentUser, stockIn);

            AlertUtil.info("Stock In Complete",
                    "Successfully added " + quantity + " units of " + selectedProduct.getName() + ".\n" +
                    "New Stock: " + (selectedProduct.getStockQuantity() + quantity));

            handleClear(null);
            loadProducts();
            loadHistory();

        } catch (Exception ex) {
            AlertUtil.error("Restock Error", "Failed to add stock: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void handleClear(ActionEvent event) {
        productCombo.setValue(null);
        currentStockLabel.setText("-");
        quantityField.clear();
        newStockLabel.setText("-");
        supplierCombo.setValue(null);
        costField.clear();
        notesArea.clear();
    }
}
