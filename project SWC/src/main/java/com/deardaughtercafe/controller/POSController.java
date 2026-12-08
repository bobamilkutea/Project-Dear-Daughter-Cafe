package com.deardaughtercafe.controller;

import com.deardaughtercafe.App;
import com.deardaughtercafe.dao.CategoryDAO;
import com.deardaughtercafe.dao.ProductDAO;
import com.deardaughtercafe.dao.TransactionDAO;
import com.deardaughtercafe.model.CartItem;
import com.deardaughtercafe.model.Category;
import com.deardaughtercafe.model.Product;
import com.deardaughtercafe.model.Transaction;
import com.deardaughtercafe.model.User;
import com.deardaughtercafe.service.POSService;
import com.deardaughtercafe.util.AlertUtil;
import com.deardaughtercafe.util.DatabaseUtil;
import com.deardaughtercafe.util.FormatUtil;
import com.deardaughtercafe.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class POSController implements Initializable {

    @FXML
    private ToggleGroup paymentGroup;

    @FXML
    private TextField searchField;

    @FXML
    private HBox categoryBox;

    @FXML
    private FlowPane productFlow;

    @FXML
    private Label orderNumberLabel;

    @FXML
    private TableView<CartItem> cartTable;

    @FXML
    private TableColumn<CartItem, String> cartNameCol;

    @FXML
    private TableColumn<CartItem, Number> cartQtyCol;

    @FXML
    private TableColumn<CartItem, String> cartTotalCol;

    @FXML
    private Button removeButton;

    @FXML
    private Button clearButton;

    @FXML
    private Label subtotalLabel;

    @FXML
    private TextField discountField;

    @FXML
    private Label totalLabel;

    @FXML
    private RadioButton cashRadio;

    @FXML
    private RadioButton cardRadio;

    @FXML
    private RadioButton ewalletRadio;

    @FXML
    private Button checkoutButton;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final POSService posService = new POSService();

    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private List<Product> allProducts = new ArrayList<>();
    private Integer selectedCategoryId = null; // null means 'All'

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupCartTable();
        setupDiscountListener();
        setupSearchListener();
        loadCategories();
        loadProducts();
        updateNextOrderNumber();
        recalculateTotals();
    }

    private void setupCartTable() {
        cartNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProductName()));
        cartQtyCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getQuantity()));
        cartTotalCol.setCellValueFactory(
                data -> new SimpleStringProperty(FormatUtil.money(data.getValue().getLineTotal())));
        cartTable.setItems(cartItems);
    }

    private void setupDiscountListener() {
        discountField.textProperty().addListener((obs, oldVal, newVal) -> recalculateTotals());
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterAndRenderProducts());
    }

    private void updateNextOrderNumber() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String nextNumber = transactionDAO.nextTransactionNumber(conn);
            orderNumberLabel.setText("Order #" + nextNumber);
        } catch (Exception ex) {
            orderNumberLabel.setText("Order #00001");
        }
    }

    private void loadCategories() {
        categoryBox.getChildren().clear();

        // "All" chip
        Button allChip = new Button("All");
        allChip.getStyleClass().addAll("category-chip", "category-chip-active");
        allChip.setOnAction(e -> {
            selectedCategoryId = null;
            updateActiveCategoryChip(allChip);
            filterAndRenderProducts();
        });
        categoryBox.getChildren().add(allChip);

        try {
            List<Category> categories = categoryDAO.findActive();
            for (Category cat : categories) {
                Button chip = new Button(cat.getName());
                chip.getStyleClass().add("category-chip");
                chip.setOnAction(e -> {
                    selectedCategoryId = cat.getId();
                    updateActiveCategoryChip(chip);
                    filterAndRenderProducts();
                });
                categoryBox.getChildren().add(chip);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateActiveCategoryChip(Button selectedChip) {
        for (javafx.scene.Node node : categoryBox.getChildren()) {
            if (node instanceof Button btn) {
                btn.getStyleClass().remove("category-chip-active");
            }
        }
        selectedChip.getStyleClass().add("category-chip-active");
    }

    public void loadProducts() {
        try {
            allProducts = productDAO.findActive();
            filterAndRenderProducts();
        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to load products: " + ex.getMessage());
        }
    }

    private void filterAndRenderProducts() {
        productFlow.getChildren().clear();
        String query = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";

        for (Product product : allProducts) {
            if (selectedCategoryId != null && product.getCategoryId() != selectedCategoryId) {
                continue;
            }
            if (!query.isEmpty() && !product.getName().toLowerCase().contains(query)) {
                continue;
            }
            productFlow.getChildren().add(createProductCard(product));
        }
    }

    private VBox createProductCard(Product product) {
        VBox card = new VBox(6);
        card.getStyleClass().add("product-card");
        card.setAlignment(Pos.TOP_LEFT);

        Label nameLabel = new Label(product.getName());
        nameLabel.getStyleClass().add("product-name");
        nameLabel.setWrapText(true);

        Label priceLabel = new Label(FormatUtil.money(product.getPrice()));
        priceLabel.getStyleClass().add("accent-text");

        Label stockLabel = new Label();
        String stockStatus = product.getStockStatus();
        stockLabel.setText("Stock: " + product.getStockQuantity());

        Button addButton = new Button("Add");
        addButton.getStyleClass().add("primary-button");
        addButton.setMaxWidth(Double.MAX_VALUE);

        if ("OUT OF STOCK".equals(stockStatus)) {
            stockLabel.getStyleClass().add("status-out-of-stock");
            stockLabel.setText("Out of Stock (0)");
            card.setOpacity(0.55);
            addButton.setDisable(true);
            addButton.setText("Unavailable");
        } else if ("LOW STOCK".equals(stockStatus)) {
            stockLabel.getStyleClass().add("status-low-stock");
            stockLabel.setText("Low Stock (" + product.getStockQuantity() + ")");
        } else {
            stockLabel.getStyleClass().add("status-in-stock");
        }

        addButton.setOnAction(e -> addToCart(product));
        card.setOnMouseClicked(e -> {
            if (!addButton.isDisabled()) {
                addToCart(product);
            }
        });

        card.getChildren().addAll(nameLabel, priceLabel, stockLabel, addButton);
        return card;
    }

    private void addToCart(Product product) {
        if (product.getStockQuantity() <= 0) {
            AlertUtil.warning("Out of Stock", product.getName() + " is currently out of stock.");
            return;
        }

        // Find existing cart item
        CartItem existing = null;
        for (CartItem item : cartItems) {
            if (item.getProduct().getId() == product.getId()) {
                existing = item;
                break;
            }
        }

        if (existing != null) {
            if (existing.getQuantity() + 1 > product.getStockQuantity()) {
                AlertUtil.warning("Stock Limit Reached",
                        "Cannot add more of " + product.getName() + ". Only " + product.getStockQuantity()
                                + " units available.");
                return;
            }
            existing.setQuantity(existing.getQuantity() + 1);
            cartTable.refresh();
        } else {
            cartItems.add(new CartItem(product, 1));
        }

        recalculateTotals();
    }

    @FXML
    public void handleRemove(ActionEvent event) {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warning("No Selection", "Please select an item in the cart to remove.");
            return;
        }
        cartItems.remove(selected);
        recalculateTotals();
    }

    @FXML
    public void handleClear(ActionEvent event) {
        if (!cartItems.isEmpty()) {
            cartItems.clear();
            discountField.setText("0.00");
            recalculateTotals();
        }
    }

    private void recalculateTotals() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            subtotal = subtotal.add(item.getLineTotal());
        }
        subtotalLabel.setText(FormatUtil.money(subtotal));

        BigDecimal discount = BigDecimal.ZERO;
        try {
            String text = discountField.getText();
            if (text != null && !text.isBlank()) {
                discount = new BigDecimal(text.trim());
                if (discount.compareTo(BigDecimal.ZERO) < 0) {
                    discount = BigDecimal.ZERO;
                }
            }
        } catch (NumberFormatException ignored) {
            discount = BigDecimal.ZERO;
        }

        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        BigDecimal total = subtotal.subtract(discount);
        totalLabel.setText(FormatUtil.money(total));
    }

    @FXML
    public void handleCheckout(ActionEvent event) {
        if (cartItems.isEmpty()) {
            AlertUtil.warning("Empty Cart", "Please add at least one product before checking out.");
            return;
        }

        User cashier = SessionManager.getCurrentUser();
        if (cashier == null) {
            AlertUtil.error("Authentication Error", "No active staff session. Please log in.");
            return;
        }

        BigDecimal discount = BigDecimal.ZERO;
        try {
            String text = discountField.getText();
            if (text != null && !text.isBlank()) {
                discount = new BigDecimal(text.trim());
            }
        } catch (NumberFormatException ex) {
            AlertUtil.warning("Invalid Discount", "Please enter a valid numeric discount amount.");
            return;
        }

        String paymentMethod = "CASH";
        if (cardRadio.isSelected()) {
            paymentMethod = "CARD";
        } else if (ewalletRadio.isSelected()) {
            paymentMethod = "E_WALLET";
        }

        try {
            // Atomic transaction in POSService
            Transaction completed = posService.checkout(cashier, new ArrayList<>(cartItems), discount, paymentMethod);

            // Show receipt dialog
            showReceiptDialog(completed);

            // Reset cart and reload stock
            cartItems.clear();
            discountField.setText("0.00");
            recalculateTotals();
            loadProducts();
            updateNextOrderNumber();

        } catch (IllegalArgumentException ex) {
            AlertUtil.error("Checkout Validation", ex.getMessage());
        } catch (Exception ex) {
            AlertUtil.error("Checkout Error", "Failed to complete transaction: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void showReceiptDialog(Transaction txn) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/deardaughtercafe/fxml/ReceiptDialog.fxml"));
            Parent root = loader.load();

            ReceiptDialogController controller = loader.getController();
            controller.setTransaction(txn);

            Stage dialog = new Stage();
            dialog.setTitle("Receipt — " + txn.getTransactionNumber());
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(checkoutButton.getScene().getWindow());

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
