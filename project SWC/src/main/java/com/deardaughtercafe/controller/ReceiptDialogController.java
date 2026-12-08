package com.deardaughtercafe.controller;

import com.deardaughtercafe.model.Transaction;
import com.deardaughtercafe.model.TransactionItem;
import com.deardaughtercafe.util.AlertUtil;
import com.deardaughtercafe.util.FormatUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class ReceiptDialogController implements Initializable {

    @FXML
    private VBox receiptContainer;

    @FXML
    private Label cafeTitleLabel;

    @FXML
    private Label txnNumberLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label cashierLabel;

    @FXML
    private TableView<TransactionItem> itemsTable;

    @FXML
    private TableColumn<TransactionItem, String> itemCol;

    @FXML
    private TableColumn<TransactionItem, Number> qtyCol;

    @FXML
    private TableColumn<TransactionItem, String> priceCol;

    @FXML
    private TableColumn<TransactionItem, String> subtotalCol;

    @FXML
    private Label subtotalLabel;

    @FXML
    private Label discountLabel;

    @FXML
    private Label totalLabel;

    @FXML
    private Label paymentMethodLabel;

    @FXML
    private Button printButton;

    @FXML
    private Button closeButton;

    private Transaction transaction;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        itemCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductName()));
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));
        priceCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.moneyPlain(d.getValue().getUnitPrice())));
        subtotalCol
                .setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.moneyPlain(d.getValue().getSubtotal())));
    }

    public void setTransaction(Transaction txn) {
        this.transaction = txn;
        if (txn == null) {
            return;
        }

        txnNumberLabel.setText(txn.getTransactionNumber());
        dateLabel.setText(FormatUtil.dateTime(txn.getTransactionDate()));
        cashierLabel.setText("Cashier: " + (txn.getCashierName() != null ? txn.getCashierName() : "Staff"));

        itemsTable.setItems(FXCollections.observableArrayList(txn.getItems()));

        subtotalLabel.setText(FormatUtil.money(txn.getSubtotal()));
        discountLabel.setText(FormatUtil.money(txn.getDiscount()));
        totalLabel.setText(FormatUtil.money(txn.getTotal()));
        paymentMethodLabel.setText("Paid via: " + txn.getPaymentMethodLabel());
    }

    @FXML
    public void handlePrint(ActionEvent event) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null) {
            boolean proceed = job.showPrintDialog(receiptContainer.getScene().getWindow());
            if (proceed) {
                boolean success = job.printPage(receiptContainer);
                if (success) {
                    job.endJob();
                    AlertUtil.info("Print Successful", "Receipt sent to printer.");
                } else {
                    AlertUtil.warning("Print Cancelled", "Could not complete printing.");
                }
            }
        } else {
            AlertUtil.info("Print Preview", "No default printer detected. Receipt preview is active.");
        }
    }

    @FXML
    public void handleClose(ActionEvent event) {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }
}
