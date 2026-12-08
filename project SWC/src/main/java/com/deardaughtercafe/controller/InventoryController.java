package com.deardaughtercafe.controller;

import com.deardaughtercafe.dao.CategoryDAO;
import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.model.Category;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.service.ReportService;
import com.deardaughtercafe.util.AlertUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class InventoryController implements Initializable {

    @FXML
    private Label totalProductsLabel;

    @FXML
    private Label inStockLabel;

    @FXML
    private Label lowStockLabel;

    @FXML
    private Label outStockLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> statusFilterCombo;

    @FXML
    private ComboBox<Category> categoryFilterCombo;

    @FXML
    private TableView<Product> inventoryTable;

    @FXML
    private TableColumn<Product, String> productCol;

    @FXML
    private TableColumn<Product, String> categoryCol;

    @FXML
    private TableColumn<Product, Number> stockCol;

    @FXML
    private TableColumn<Product, Number> minCol;

    @FXML
    private TableColumn<Product, String> statusCol;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ReportService reportService = new ReportService();

    private final ObservableList<Product> displayedProducts = FXCollections.observableArrayList();
    private List<Product> allProducts = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        setupFilters();
        loadCategories();
        loadInventory();
    }

    private void setupTableColumns() {
        productCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        categoryCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoryName()));
        stockCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStockQuantity()));
        minCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getMinimumStock()));
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStockStatus()));

        // Custom cell for visual badges
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(status);
                    getStyleClass().removeAll("badge-in", "badge-low", "badge-out");
                    switch (status) {
                        case "IN STOCK" -> getStyleClass().add("badge-in");
                        case "LOW STOCK" -> getStyleClass().add("badge-low");
                        case "OUT OF STOCK" -> getStyleClass().add("badge-out");
                    }
                }
            }
        });

        inventoryTable.setItems(displayedProducts);
    }

    private void setupFilters() {
        statusFilterCombo.getItems().setAll("ALL STATUSES", "IN STOCK", "LOW STOCK", "OUT OF STOCK");
        statusFilterCombo.setValue("ALL STATUSES");
        statusFilterCombo.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        categoryFilterCombo.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }

    private void loadCategories() {
        try {
            List<Category> categories = categoryDAO.findActive();
            Category allCategory = new Category();
            allCategory.setId(0);
            allCategory.setName("All Categories");

            ObservableList<Category> items = FXCollections.observableArrayList();
            items.add(allCategory);
            items.addAll(categories);

            categoryFilterCombo.setItems(items);
            categoryFilterCombo.setValue(allCategory);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void loadInventory() {
        try {
            allProducts = productDAO.findAll();
            applyFilters();
            updateKPIs();
        } catch (Exception ex) {
            AlertUtil.error("Inventory Error", "Failed to load inventory: " + ex.getMessage());
        }
    }

    private void updateKPIs() {
        int total = allProducts.size();
        int low = 0;
        int out = 0;
        int in = 0;

        for (Product p : allProducts) {
            String s = p.getStockStatus();
            if ("OUT OF STOCK".equals(s)) {
                out++;
            } else if ("LOW STOCK".equals(s)) {
                low++;
            } else {
                in++;
            }
        }

        totalProductsLabel.setText(String.valueOf(total));
        inStockLabel.setText(String.valueOf(in));
        lowStockLabel.setText(String.valueOf(low));
        outStockLabel.setText(String.valueOf(out));
    }

    private void applyFilters() {
        String query = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";
        String statusFilter = statusFilterCombo.getValue();
        Category cat = categoryFilterCombo.getValue();
        Integer catId = (cat != null && cat.getId() > 0) ? cat.getId() : null;

        List<Product> filtered = new ArrayList<>();
        for (Product p : allProducts) {
            // Category filter
            if (catId != null && p.getCategoryId() != catId) {
                continue;
            }
            // Status filter
            if (statusFilter != null && !"ALL STATUSES".equals(statusFilter)
                    && !statusFilter.equals(p.getStockStatus())) {
                continue;
            }
            // Text search
            if (!query.isEmpty()) {
                boolean matchName = p.getName() != null && p.getName().toLowerCase().contains(query);
                boolean matchCat = p.getCategoryName() != null && p.getCategoryName().toLowerCase().contains(query);
                if (!matchName && !matchCat) {
                    continue;
                }
            }
            filtered.add(p);
        }

        displayedProducts.setAll(filtered);
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        searchField.clear();
        statusFilterCombo.setValue("ALL STATUSES");
        if (!categoryFilterCombo.getItems().isEmpty()) {
            categoryFilterCombo.setValue(categoryFilterCombo.getItems().get(0));
        }
        loadInventory();
    }

    @FXML
    public void handleGoToRestock(ActionEvent event) {
        Product selected = inventoryTable.getSelectionModel().getSelectedItem();
        MainController main = MainController.getInstance();
        if (main != null) {
            main.showStockIn();
            // If StockIn is open, we can pass the product
            if (selected != null) {
                StockInController.setPrefilledProduct(selected);
            }
        }
    }
}
