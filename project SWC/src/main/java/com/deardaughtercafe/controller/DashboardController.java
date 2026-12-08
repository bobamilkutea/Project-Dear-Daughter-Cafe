package com.deardaughtercafe.controller;

import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.dao.TransactionDAO;
import com.deardaughtercafe.model.DailySales;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.model.ProductSales;
import com.deardaughtercafe.model.Transaction;
import com.deardaughtercafe.service.ReportService;
import com.deardaughtercafe.util.AlertUtil;
import com.deardaughtercafe.util.FormatUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML
    private Label todaySalesLabel;

    @FXML
    private Label todayTxnLabel;

    @FXML
    private Label productCountLabel;

    @FXML
    private Label lowStockLabel;

    @FXML
    private Label outStockLabel;

    @FXML
    private BarChart<String, Number> salesChart;

    @FXML
    private PieChart categoryChart;

    @FXML
    private TableView<Transaction> recentTable;

    @FXML
    private TableColumn<Transaction, String> recentNumberCol;

    @FXML
    private TableColumn<Transaction, String> recentCashierCol;

    @FXML
    private TableColumn<Transaction, String> recentTotalCol;

    @FXML
    private TableColumn<Transaction, String> recentPayCol;

    @FXML
    private TableView<ProductSales> bestSellerTable;

    @FXML
    private TableColumn<ProductSales, String> bestNameCol;

    @FXML
    private TableColumn<ProductSales, Number> bestQtyCol;

    @FXML
    private TableView<Product> lowStockTable;

    @FXML
    private TableColumn<Product, String> lowNameCol;

    @FXML
    private TableColumn<Product, Number> lowQtyCol;

    private final ReportService reportService = new ReportService();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        loadDashboardData();
    }

    private void setupTableColumns() {
        recentNumberCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTransactionNumber()));
        recentCashierCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCashierName()));
        recentTotalCol
                .setCellValueFactory(data -> new SimpleStringProperty(FormatUtil.money(data.getValue().getTotal())));
        recentPayCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPaymentMethodLabel()));

        bestNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        bestQtyCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getQuantity()));

        lowNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        lowQtyCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getStockQuantity()));
    }

    public void loadDashboardData() {
        try {
            // KPI Stat Cards
            BigDecimal todayTotal = transactionDAO.todaySales();
            todaySalesLabel.setText(FormatUtil.money(todayTotal));

            int todayTxnCount = transactionDAO.todayCount();
            todayTxnLabel.setText(String.valueOf(todayTxnCount));

            int totalProducts = reportService.productCount();
            productCountLabel.setText(String.valueOf(totalProducts));

            int lowStock = reportService.lowStockCount();
            lowStockLabel.setText(String.valueOf(lowStock));

            int outStock = reportService.outOfStockCount();
            outStockLabel.setText(String.valueOf(outStock));

            // Sales Summary Chart (Last 7 Days)
            LocalDate to = LocalDate.now();
            LocalDate from = to.minusDays(6);
            List<DailySales> dailyList = reportService.dailySales(from, to);

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Revenue (RM)");
            DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("EEE dd");

            for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
                final LocalDate d = date;
                DailySales match = dailyList.stream()
                        .filter(s -> s.getDate().equals(d))
                        .findFirst()
                        .orElse(null);

                double amount = (match != null && match.getTotal() != null) ? match.getTotal().doubleValue() : 0.0;
                series.getData().add(new XYChart.Data<>(dayFmt.format(date), amount));
            }
            salesChart.getData().setAll(series);

            // Category Sales Pie Chart
            List<ProductSales> categorySales = reportService.categorySales(from, to);
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            for (ProductSales cs : categorySales) {
                if (cs.getRevenue() != null && cs.getRevenue().compareTo(BigDecimal.ZERO) > 0) {
                    pieData.add(new PieChart.Data(cs.getName(), cs.getRevenue().doubleValue()));
                }
            }
            categoryChart.setData(pieData);

            // Recent Transactions Table (latest 6)
            List<Transaction> recentTxns = transactionDAO.findRecent(6);
            recentTable.setItems(FXCollections.observableArrayList(recentTxns));

            // Best-Selling Products Table
            List<ProductSales> bestSellers = reportService.bestSellers(from, to);
            bestSellerTable.setItems(FXCollections.observableArrayList(bestSellers));

            // Low-Stock Products Table
            List<Product> lowStockProducts = productDAO.findLowStock();
            lowStockTable.setItems(FXCollections.observableArrayList(lowStockProducts));

        } catch (Exception ex) {
            AlertUtil.error("Dashboard Error", "Failed to load dashboard data: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
