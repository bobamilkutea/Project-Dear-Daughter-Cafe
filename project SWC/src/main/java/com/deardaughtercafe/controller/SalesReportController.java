package com.deardaughtercafe.controller;

import com.deardaughtercafe.model.DailySales;
import com.deardaughtercafe.model.ProductSales;
import com.deardaughtercafe.service.ReportService;
import com.deardaughtercafe.util.AlertUtil;
import com.deardaughtercafe.util.FormatUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class SalesReportController implements Initializable {

    @FXML
    private Button todayBtn;

    @FXML
    private Button weekBtn;

    @FXML
    private Button monthBtn;

    @FXML
    private Button allTimeBtn;

    @FXML
    private DatePicker fromPicker;

    @FXML
    private DatePicker toPicker;

    @FXML
    private Label totalRevenueLabel;

    @FXML
    private Label totalTxnLabel;

    @FXML
    private Label avgTxnLabel;

    @FXML
    private Label topSellerLabel;

    @FXML
    private BarChart<String, Number> salesTrendChart;

    @FXML
    private PieChart categoryShareChart;

    @FXML
    private TableView<ProductSales> bestSellersTable;

    @FXML
    private TableColumn<ProductSales, String> rankCol;

    @FXML
    private TableColumn<ProductSales, String> productCol;

    @FXML
    private TableColumn<ProductSales, Number> qtyCol;

    @FXML
    private TableColumn<ProductSales, String> revenueCol;

    private final ReportService reportService = new ReportService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        // Default to last 7 days (weekly)
        handleThisWeek(null);
    }

    private void setupTableColumns() {
        productCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));
        revenueCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.money(d.getValue().getRevenue())));

        // Display 1-based rank in first column
        rankCol.setCellValueFactory(d -> {
            int index = bestSellersTable.getItems().indexOf(d.getValue()) + 1;
            return new SimpleStringProperty("#" + index);
        });
    }

    @FXML
    public void handleToday(ActionEvent event) {
        LocalDate today = LocalDate.now();
        fromPicker.setValue(today);
        toPicker.setValue(today);
        updatePresetButtons(todayBtn);
        generateReport(today, today);
    }

    @FXML
    public void handleThisWeek(ActionEvent event) {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(6);
        fromPicker.setValue(weekAgo);
        toPicker.setValue(today);
        updatePresetButtons(weekBtn);
        generateReport(weekAgo, today);
    }

    @FXML
    public void handleThisMonth(ActionEvent event) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        fromPicker.setValue(monthStart);
        toPicker.setValue(today);
        updatePresetButtons(monthBtn);
        generateReport(monthStart, today);
    }

    @FXML
    public void handleAllTime(ActionEvent event) {
        LocalDate from = LocalDate.of(2020, 1, 1);
        LocalDate to = LocalDate.now();
        fromPicker.setValue(from);
        toPicker.setValue(to);
        updatePresetButtons(allTimeBtn);
        generateReport(from, to);
    }

    @FXML
    public void handleCustomApply(ActionEvent event) {
        LocalDate from = fromPicker.getValue();
        LocalDate to = toPicker.getValue();
        if (from == null || to == null) {
            AlertUtil.warning("Invalid Range", "Please select both From and To dates.");
            return;
        }
        if (from.isAfter(to)) {
            AlertUtil.warning("Invalid Range", "From date cannot be after To date.");
            return;
        }
        clearPresetButtons();
        generateReport(from, to);
    }

    private void updatePresetButtons(Button active) {
        clearPresetButtons();
        if (active != null) {
            active.getStyleClass().add("category-chip-active");
        }
    }

    private void clearPresetButtons() {
        todayBtn.getStyleClass().remove("category-chip-active");
        weekBtn.getStyleClass().remove("category-chip-active");
        monthBtn.getStyleClass().remove("category-chip-active");
        allTimeBtn.getStyleClass().remove("category-chip-active");
    }

    private void generateReport(LocalDate from, LocalDate to) {
        try {
            // KPI metrics
            BigDecimal totalRev = reportService.totalSales(from, to);
            int txnCount = reportService.transactionCount(from, to);
            BigDecimal avgTicket = reportService.averageTransaction(from, to);

            totalRevenueLabel.setText(FormatUtil.money(totalRev));
            totalTxnLabel.setText(String.valueOf(txnCount));
            avgTxnLabel.setText(FormatUtil.money(avgTicket));

            // Best-selling products
            List<ProductSales> bestSellers = reportService.bestSellers(from, to);
            bestSellersTable.setItems(FXCollections.observableArrayList(bestSellers));

            if (!bestSellers.isEmpty()) {
                topSellerLabel.setText(bestSellers.get(0).getName() + " (" + bestSellers.get(0).getQuantity() + " sold)");
            } else {
                topSellerLabel.setText("-");
            }

            // Sales Trend BarChart
            List<DailySales> daily = reportService.dailySales(from, to);
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Revenue (RM)");
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");

            for (DailySales ds : daily) {
                series.getData().add(new XYChart.Data<>(fmt.format(ds.getDate()), ds.getTotal().doubleValue()));
            }
            salesTrendChart.getData().setAll(series);

            // Category Share PieChart
            List<ProductSales> catSales = reportService.categorySales(from, to);
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            for (ProductSales cs : catSales) {
                if (cs.getRevenue() != null && cs.getRevenue().compareTo(BigDecimal.ZERO) > 0) {
                    pieData.add(new PieChart.Data(cs.getName() + " (RM " + FormatUtil.moneyPlain(cs.getRevenue()) + ")", cs.getRevenue().doubleValue()));
                }
            }
            categoryShareChart.setData(pieData);

        } catch (Exception ex) {
            AlertUtil.error("Report Error", "Failed to compute sales analytics: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
