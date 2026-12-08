package com.deardaughtercafe.controller;

import com.deardaughtercafe.dao.InventoryDAO;
import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.dao.StockInDAO;
import com.deardaughtercafe.model.InventoryMovement;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.model.StockIn;
import com.deardaughtercafe.service.ReportService;
import com.deardaughtercafe.util.AlertUtil;
import com.deardaughtercafe.util.FormatUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class InventoryReportController implements Initializable {

    @FXML
    private Label totalProductsLabel;

    @FXML
    private Label lowStockLabel;

    @FXML
    private Label outStockLabel;

    @FXML
    private Label totalUnitsLabel;

    // Tab 1: Low Stock & Reorder Alerts Table
    @FXML
    private TableView<Product> alertTable;

    @FXML
    private TableColumn<Product, String> alertProductCol;

    @FXML
    private TableColumn<Product, String> alertCategoryCol;

    @FXML
    private TableColumn<Product, Number> alertCurrentCol;

    @FXML
    private TableColumn<Product, Number> alertMinCol;

    @FXML
    private TableColumn<Product, String> alertStatusCol;

    // Tab 2: Stock Movements Audit Table
    @FXML
    private TableView<InventoryMovement> movementTable;

    @FXML
    private TableColumn<InventoryMovement, String> moveDateCol;

    @FXML
    private TableColumn<InventoryMovement, String> moveProductCol;

    @FXML
    private TableColumn<InventoryMovement, String> moveTypeCol;

    @FXML
    private TableColumn<InventoryMovement, Number> moveQtyCol;

    @FXML
    private TableColumn<InventoryMovement, Number> movePrevCol;

    @FXML
    private TableColumn<InventoryMovement, Number> moveNewCol;

    @FXML
    private TableColumn<InventoryMovement, String> moveUserCol;

    // Tab 3: Recent Restocks Table
    @FXML
    private TableView<StockIn> restockTable;

    @FXML
    private TableColumn<StockIn, String> restockDateCol;

    @FXML
    private TableColumn<StockIn, String> restockProductCol;

    @FXML
    private TableColumn<StockIn, Number> restockQtyCol;

    @FXML
    private TableColumn<StockIn, String> restockSupplierCol;

    @FXML
    private TableColumn<StockIn, String> restockCostCol;

    @FXML
    private TableColumn<StockIn, String> restockUserCol;

    private final ProductDAO productDAO = new ProductDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final StockInDAO stockInDAO = new StockInDAO();
    private final ReportService reportService = new ReportService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupAlertTable();
        setupMovementTable();
        setupRestockTable();
        loadReportData();
    }

    private void setupAlertTable() {
        alertProductCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        alertCategoryCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoryName()));
        alertCurrentCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStockQuantity()));
        alertMinCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getMinimumStock()));
        alertStatusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStockStatus()));

        alertStatusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().removeAll("badge-low", "badge-out");
                } else {
                    setText(item);
                    getStyleClass().removeAll("badge-low", "badge-out");
                    if ("OUT OF STOCK".equals(item)) {
                        getStyleClass().add("badge-out");
                    } else {
                        getStyleClass().add("badge-low");
                    }
                }
            }
        });
    }

    private void setupMovementTable() {
        moveDateCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.dateTime(d.getValue().getCreatedAt())));
        moveProductCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductName()));
        moveTypeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMovementType()));
        moveQtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));
        movePrevCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getPreviousStock()));
        moveNewCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getNewStock()));
        moveUserCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserName()));
    }

    private void setupRestockTable() {
        restockDateCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.dateTime(d.getValue().getCreatedAt())));
        restockProductCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductName()));
        restockQtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));
        restockSupplierCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSupplierName() != null ? d.getValue().getSupplierName() : "-"));
        restockCostCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPurchaseCost() != null ? FormatUtil.money(d.getValue().getPurchaseCost()) : "-"));
        restockUserCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserName()));
    }

    public void loadReportData() {
        try {
            // Summary KPIs
            int total = reportService.productCount();
            int low = reportService.lowStockCount();
            int out = reportService.outOfStockCount();

            List<Product> all = productDAO.findAll();
            int units = 0;
            List<Product> needingAttention = new ArrayList<>();
            for (Product p : all) {
                units += p.getStockQuantity();
                if ("LOW STOCK".equals(p.getStockStatus()) || "OUT OF STOCK".equals(p.getStockStatus())) {
                    needingAttention.add(p);
                }
            }

            totalProductsLabel.setText(String.valueOf(total));
            lowStockLabel.setText(String.valueOf(low));
            outStockLabel.setText(String.valueOf(out));
            totalUnitsLabel.setText(String.valueOf(units));

            // Load tables
            alertTable.setItems(FXCollections.observableArrayList(needingAttention));

            List<InventoryMovement> movements = inventoryDAO.findRecent(40);
            movementTable.setItems(FXCollections.observableArrayList(movements));

            List<StockIn> restocks = stockInDAO.findRecent(30);
            restockTable.setItems(FXCollections.observableArrayList(restocks));

        } catch (Exception ex) {
            AlertUtil.error("Report Error", "Failed to load inventory report: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        loadReportData();
    }
}
