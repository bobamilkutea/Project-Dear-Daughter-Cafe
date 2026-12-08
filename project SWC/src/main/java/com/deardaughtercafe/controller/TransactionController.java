package com.deardaughtercafe.controller;

import com.deardaughtercafe.App;
import com.deardaughtercafe.dao.TransactionDAO;
import com.deardaughtercafe.model.Transaction;
import com.deardaughtercafe.model.TransactionItem;
import com.deardaughtercafe.util.AlertUtil;
import com.deardaughtercafe.util.FormatUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class TransactionController implements Initializable {

    @FXML
    private TextField searchField;

    @FXML
    private DatePicker fromDatePicker;

    @FXML
    private DatePicker toDatePicker;

    @FXML
    private ComboBox<String> paymentMethodCombo;

    @FXML
    private TableView<Transaction> transactionTable;

    @FXML
    private TableColumn<Transaction, String> txnNumberCol;

    @FXML
    private TableColumn<Transaction, String> dateCol;

    @FXML
    private TableColumn<Transaction, String> timeCol;

    @FXML
    private TableColumn<Transaction, String> cashierCol;

    @FXML
    private TableColumn<Transaction, String> subtotalCol;

    @FXML
    private TableColumn<Transaction, String> discountCol;

    @FXML
    private TableColumn<Transaction, String> totalCol;

    @FXML
    private TableColumn<Transaction, String> paymentCol;

    @FXML
    private TableColumn<Transaction, String> statusCol;

    // Details side panel
    @FXML
    private Label detailTxnLabel;

    @FXML
    private Label detailCashierLabel;

    @FXML
    private Label detailDateLabel;

    @FXML
    private Label detailPaymentLabel;

    @FXML
    private TableView<TransactionItem> itemsTable;

    @FXML
    private TableColumn<TransactionItem, String> itemCol;

    @FXML
    private TableColumn<TransactionItem, Number> qtyCol;

    @FXML
    private TableColumn<TransactionItem, String> priceCol;

    @FXML
    private TableColumn<TransactionItem, String> lineTotalCol;

    @FXML
    private Label detailSubtotalLabel;

    @FXML
    private Label detailDiscountLabel;

    @FXML
    private Label detailTotalLabel;

    @FXML
    private Button viewReceiptButton;

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ObservableList<Transaction> transactionList = FXCollections.observableArrayList();
    private final ObservableList<TransactionItem> itemsList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTransactionTable();
        setupItemsTable();
        setupFilters();
        loadTransactions();
    }

    private void setupTransactionTable() {
        txnNumberCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTransactionNumber()));
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.date(d.getValue().getTransactionDate())));
        timeCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.time(d.getValue().getTransactionDate())));
        cashierCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCashierName()));
        subtotalCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.money(d.getValue().getSubtotal())));
        discountCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.money(d.getValue().getDiscount())));
        totalCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.money(d.getValue().getTotal())));
        paymentCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPaymentMethodLabel()));
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        transactionTable.setItems(transactionList);

        transactionTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                showDetails(selected);
            }
        });
    }

    private void setupItemsTable() {
        itemCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductName()));
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));
        priceCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.moneyPlain(d.getValue().getUnitPrice())));
        lineTotalCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.moneyPlain(d.getValue().getSubtotal())));

        itemsTable.setItems(itemsList);
    }

    private void setupFilters() {
        paymentMethodCombo.getItems().setAll("ALL", "CASH", "CARD", "E_WALLET");
        paymentMethodCombo.setValue("ALL");

        searchField.setOnAction(e -> handleFilter(null));
        paymentMethodCombo.setOnAction(e -> handleFilter(null));
        fromDatePicker.setOnAction(e -> handleFilter(null));
        toDatePicker.setOnAction(e -> handleFilter(null));
    }

    public void loadTransactions() {
        handleFilter(null);
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        String keyword = searchField.getText() != null ? searchField.getText().trim() : "";
        LocalDate from = fromDatePicker.getValue();
        LocalDate to = toDatePicker.getValue();
        String payment = paymentMethodCombo.getValue();

        try {
            List<Transaction> results = transactionDAO.search(keyword, from, to, payment);
            transactionList.setAll(results);
            if (!results.isEmpty()) {
                transactionTable.getSelectionModel().selectFirst();
            } else {
                clearDetails();
            }
        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to load transactions: " + ex.getMessage());
        }
    }

    @FXML
    public void handleReset(ActionEvent event) {
        searchField.clear();
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
        paymentMethodCombo.setValue("ALL");
        handleFilter(null);
    }

    private void showDetails(Transaction txn) {
        detailTxnLabel.setText(txn.getTransactionNumber());
        detailCashierLabel.setText("Cashier: " + (txn.getCashierName() != null ? txn.getCashierName() : "-"));
        detailDateLabel.setText(FormatUtil.dateTime(txn.getTransactionDate()));
        detailPaymentLabel.setText("Payment: " + txn.getPaymentMethodLabel());

        detailSubtotalLabel.setText(FormatUtil.money(txn.getSubtotal()));
        detailDiscountLabel.setText(FormatUtil.money(txn.getDiscount()));
        detailTotalLabel.setText(FormatUtil.money(txn.getTotal()));

        try {
            List<TransactionItem> items = transactionDAO.findItems(txn.getId());
            txn.setItems(items);
            itemsList.setAll(items);
            viewReceiptButton.setDisable(false);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void clearDetails() {
        detailTxnLabel.setText("-");
        detailCashierLabel.setText("-");
        detailDateLabel.setText("-");
        detailPaymentLabel.setText("-");
        detailSubtotalLabel.setText("RM 0.00");
        detailDiscountLabel.setText("RM 0.00");
        detailTotalLabel.setText("RM 0.00");
        itemsList.clear();
        viewReceiptButton.setDisable(true);
    }

    @FXML
    public void handleViewReceipt(ActionEvent event) {
        Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warning("No Selection", "Please select a transaction to view its receipt.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/deardaughtercafe/fxml/ReceiptDialog.fxml"));
            Parent root = loader.load();

            ReceiptDialogController controller = loader.getController();
            controller.setTransaction(selected);

            Stage dialog = new Stage();
            dialog.setTitle("Receipt — " + selected.getTransactionNumber());
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(viewReceiptButton.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(App.class.getResource("/com/deardaughtercafe/css/style.css").toExternalForm());
            dialog.setScene(scene);
            dialog.showAndWait();

        } catch (IOException ex) {
            AlertUtil.error("Receipt Display Error", "Could not show receipt: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
