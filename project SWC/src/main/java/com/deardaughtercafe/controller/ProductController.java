package com.deardaughtercafe.controller;

import com.deardaughtercafe.dao.CategoryDAO;
import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.model.Category;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.model.User;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ProductController implements Initializable {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Product> productTable;

    @FXML
    private TableColumn<Product, Number> idCol;

    @FXML
    private TableColumn<Product, String> nameCol;

    @FXML
    private TableColumn<Product, String> categoryCol;

    @FXML
    private TableColumn<Product, String> priceCol;

    @FXML
    private TableColumn<Product, Number> stockCol;

    @FXML
    private TableColumn<Product, Number> minCol;

    @FXML
    private TableColumn<Product, String> statusCol;

    @FXML
    private TextField idField;

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<Category> categoryCombo;

    @FXML
    private TextField priceField;

    @FXML
    private TextField stockField;

    @FXML
    private TextField minStockField;

    @FXML
    private CheckBox activeCheck;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private final ObservableList<Category> categoryList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        loadCategories();
        loadProducts();
        setupSelectionListener();
        setupSearchListener();
    }

    private void setupTableColumns() {
        idCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        categoryCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoryName()));
        priceCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.money(d.getValue().getPrice())));
        stockCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStockQuantity()));
        minCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getMinimumStock()));
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        productTable.setItems(productList);
    }

    private void setupSelectionListener() {
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch(null));
    }

    private void populateForm(Product p) {
        idField.setText(String.valueOf(p.getId()));
        nameField.setText(p.getName());
        priceField.setText(p.getPrice() != null ? p.getPrice().toPlainString() : "");
        stockField.setText(String.valueOf(p.getStockQuantity()));
        minStockField.setText(String.valueOf(p.getMinimumStock()));
        activeCheck.setSelected("ACTIVE".equalsIgnoreCase(p.getStatus()));

        for (Category c : categoryCombo.getItems()) {
            if (c.getId() == p.getCategoryId()) {
                categoryCombo.setValue(c);
                break;
            }
        }
    }

    public void loadCategories() {
        try {
            List<Category> categories = categoryDAO.findActive();
            categoryList.setAll(categories);
            categoryCombo.setItems(categoryList);
        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to load categories: " + ex.getMessage());
        }
    }

    public void loadProducts() {
        try {
            List<Product> products = productDAO.findAll();
            productList.setAll(products);
        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to load products: " + ex.getMessage());
        }
    }

    @FXML
    public void handleSearch(ActionEvent event) {
        String keyword = searchField.getText() != null ? searchField.getText().trim() : "";
        try {
            if (keyword.isEmpty()) {
                loadProducts();
            } else {
                List<Product> results = productDAO.search(keyword);
                productList.setAll(results);
            }
        } catch (Exception ex) {
            AlertUtil.error("Search Error", "Search failed: " + ex.getMessage());
        }
    }

    @FXML
    public void handleAdd(ActionEvent event) {
        if (!validateInput()) {
            return;
        }

        try {
            Product p = new Product();
            p.setName(nameField.getText().trim());
            p.setCategoryId(categoryCombo.getValue().getId());
            p.setPrice(new BigDecimal(priceField.getText().trim()));
            p.setStockQuantity(Integer.parseInt(stockField.getText().trim()));
            p.setMinimumStock(Integer.parseInt(minStockField.getText().trim()));
            p.setStatus(activeCheck.isSelected() ? "ACTIVE" : "INACTIVE");

            productDAO.insert(p);
            AlertUtil.info("Success", "Product '" + p.getName() + "' was added successfully.");
            handleClear(null);
            loadProducts();

        } catch (Exception ex) {
            AlertUtil.error("Save Error", "Could not add product: " + ex.getMessage());
        }
    }

    @FXML
    public void handleUpdate(ActionEvent event) {
        if (idField.getText() == null || idField.getText().isBlank()) {
            AlertUtil.warning("No Product Selected", "Please select a product from the table to edit.");
            return;
        }

        if (!validateInput()) {
            return;
        }

        try {
            int id = Integer.parseInt(idField.getText().trim());
            Product p = new Product();
            p.setId(id);
            p.setName(nameField.getText().trim());
            p.setCategoryId(categoryCombo.getValue().getId());
            p.setPrice(new BigDecimal(priceField.getText().trim()));
            p.setStockQuantity(Integer.parseInt(stockField.getText().trim()));
            p.setMinimumStock(Integer.parseInt(minStockField.getText().trim()));
            p.setStatus(activeCheck.isSelected() ? "ACTIVE" : "INACTIVE");

            productDAO.update(p);
            AlertUtil.info("Success", "Product '" + p.getName() + "' updated successfully.");
            loadProducts();

        } catch (Exception ex) {
            AlertUtil.error("Update Error", "Could not update product: " + ex.getMessage());
        }
    }

    @FXML
    public void handleToggleStatus(ActionEvent event) {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warning("No Selection", "Please select a product from the table.");
            return;
        }

        String newStatus = "ACTIVE".equalsIgnoreCase(selected.getStatus()) ? "INACTIVE" : "ACTIVE";
        String prompt = "Are you sure you want to change status of '" + selected.getName() + "' to " + newStatus + "?";

        if (AlertUtil.confirm("Change Product Status", prompt)) {
            try {
                selected.setStatus(newStatus);
                productDAO.update(selected);
                loadProducts();
                populateForm(selected);
                AlertUtil.info("Status Updated", "Product status changed to " + newStatus);
            } catch (Exception ex) {
                AlertUtil.error("Error", "Could not change status: " + ex.getMessage());
            }
        }
    }

    @FXML
    public void handleClear(ActionEvent event) {
        idField.clear();
        nameField.clear();
        priceField.clear();
        stockField.clear();
        minStockField.clear();
        activeCheck.setSelected(true);
        categoryCombo.setValue(null);
        productTable.getSelectionModel().clearSelection();
    }

    private boolean validateInput() {
        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        if (name.isEmpty()) {
            AlertUtil.warning("Validation Error", "Product name is required.");
            nameField.requestFocus();
            return false;
        }

        if (categoryCombo.getValue() == null) {
            AlertUtil.warning("Validation Error", "Please select a category.");
            categoryCombo.requestFocus();
            return false;
        }

        try {
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                AlertUtil.warning("Validation Error", "Price must be greater than RM 0.00.");
                priceField.requestFocus();
                return false;
            }
        } catch (Exception ex) {
            AlertUtil.warning("Validation Error", "Please enter a valid price (e.g., 8.50).");
            priceField.requestFocus();
            return false;
        }

        try {
            int stock = Integer.parseInt(stockField.getText().trim());
            if (stock < 0) {
                AlertUtil.warning("Validation Error", "Stock quantity cannot be negative.");
                stockField.requestFocus();
                return false;
            }
        } catch (Exception ex) {
            AlertUtil.warning("Validation Error", "Please enter a valid whole number for stock quantity.");
            stockField.requestFocus();
            return false;
        }

        try {
            int minStock = Integer.parseInt(minStockField.getText().trim());
            if (minStock < 0) {
                AlertUtil.warning("Validation Error", "Minimum stock cannot be negative.");
                minStockField.requestFocus();
                return false;
            }
        } catch (Exception ex) {
            AlertUtil.warning("Validation Error", "Please enter a valid whole number for minimum stock.");
            minStockField.requestFocus();
            return false;
        }

        return true;
    }
}
