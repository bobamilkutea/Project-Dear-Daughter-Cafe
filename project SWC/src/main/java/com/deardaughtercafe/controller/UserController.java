package com.deardaughtercafe.controller;

import com.deardaughtercafe.dao.UserDAO;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class UserController implements Initializable {

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, Number> idCol;

    @FXML
    private TableColumn<User, String> nameCol;

    @FXML
    private TableColumn<User, String> usernameCol;

    @FXML
    private TableColumn<User, String> roleCol;

    @FXML
    private TableColumn<User, String> statusCol;

    @FXML
    private TableColumn<User, String> createdCol;

    @FXML
    private TextField idField;

    @FXML
    private TextField nameField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<String> roleCombo;

    @FXML
    private ComboBox<String> statusCombo;

    private final UserDAO userDAO = new UserDAO();
    private final ObservableList<User> userList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        setupCombos();
        loadUsers();
        setupSelectionListener();
    }

    private void setupTableColumns() {
        idCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        usernameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        roleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRole()));
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        createdCol.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.date(d.getValue().getCreatedAt())));

        userTable.setItems(userList);
    }

    private void setupCombos() {
        roleCombo.getItems().setAll("ADMIN", "MANAGER", "CASHIER");
        statusCombo.getItems().setAll("ACTIVE", "INACTIVE");
    }

    private void setupSelectionListener() {
        userTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });
    }

    private void populateForm(User u) {
        idField.setText(String.valueOf(u.getId()));
        nameField.setText(u.getName());
        usernameField.setText(u.getUsername());
        passwordField.clear(); // do not display hash
        roleCombo.setValue(u.getRole());
        statusCombo.setValue(u.getStatus());
    }

    public void loadUsers() {
        try {
            List<User> users = userDAO.findAll();
            userList.setAll(users);
        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to load staff accounts: " + ex.getMessage());
        }
    }

    @FXML
    public void handleAddUser(ActionEvent event) {
        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText().trim() : "";
        String role = roleCombo.getValue();
        String status = statusCombo.getValue();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || role == null || status == null) {
            AlertUtil.warning("Validation Error", "All fields including password are required for a new user.");
            return;
        }

        try {
            if (userDAO.usernameExists(username, null)) {
                AlertUtil.warning("Validation Error", "The username '" + username + "' is already in use.");
                usernameField.requestFocus();
                return;
            }

            User user = new User();
            user.setName(name);
            user.setUsername(username);
            user.setPassword(password);
            user.setRole(role);
            user.setStatus(status);

            userDAO.insert(user);
            AlertUtil.info("User Created", "Staff account '" + username + "' was added successfully.");
            handleClear(null);
            loadUsers();

        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to create user: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void handleUpdateUser(ActionEvent event) {
        if (idField.getText() == null || idField.getText().isBlank()) {
            AlertUtil.warning("No Selection", "Please select a staff member to update.");
            return;
        }

        int id = Integer.parseInt(idField.getText().trim());
        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String role = roleCombo.getValue();
        String status = statusCombo.getValue();

        if (name.isEmpty() || username.isEmpty() || role == null || status == null) {
            AlertUtil.warning("Validation Error", "Name, username, role, and status cannot be empty.");
            return;
        }

        // Prevent self-deactivation or demoting current admin
        User current = SessionManager.getCurrentUser();
        if (current != null && current.getId() == id) {
            if (!"ACTIVE".equalsIgnoreCase(status)) {
                AlertUtil.warning("Permission Warning", "You cannot deactivate your own currently active account.");
                return;
            }
            if (!"ADMIN".equalsIgnoreCase(role)) {
                AlertUtil.warning("Permission Warning", "You cannot revoke your own administrator privileges.");
                return;
            }
        }

        try {
            if (userDAO.usernameExists(username, id)) {
                AlertUtil.warning("Validation Error", "The username '" + username + "' is already taken by another account.");
                usernameField.requestFocus();
                return;
            }

            User user = new User();
            user.setId(id);
            user.setName(name);
            user.setUsername(username);
            user.setRole(role);
            user.setStatus(status);

            userDAO.update(user);
            AlertUtil.info("User Updated", "Staff details updated successfully.");
            loadUsers();

        } catch (Exception ex) {
            AlertUtil.error("Error", "Failed to update user: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void handleResetPassword(ActionEvent event) {
        if (idField.getText() == null || idField.getText().isBlank()) {
            AlertUtil.warning("No Selection", "Please select a staff member to reset password.");
            return;
        }

        String newPassword = passwordField.getText() != null ? passwordField.getText().trim() : "";
        if (newPassword.isEmpty()) {
            AlertUtil.warning("Validation Error", "Please type the new password in the password field.");
            passwordField.requestFocus();
            return;
        }

        int id = Integer.parseInt(idField.getText().trim());
        String username = usernameField.getText().trim();

        if (AlertUtil.confirm("Confirm Password Reset", "Reset password for user '" + username + "'?")) {
            try {
                userDAO.updatePassword(id, newPassword);
                passwordField.clear();
                AlertUtil.info("Password Reset", "Password for '" + username + "' has been updated.");
            } catch (Exception ex) {
                AlertUtil.error("Error", "Could not reset password: " + ex.getMessage());
            }
        }
    }

    @FXML
    public void handleToggleStatus(ActionEvent event) {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warning("No Selection", "Please select a user from the table.");
            return;
        }

        User current = SessionManager.getCurrentUser();
        if (current != null && current.getId() == selected.getId()) {
            AlertUtil.warning("Permission Warning", "You cannot deactivate your own logged-in account.");
            return;
        }

        String newStatus = "ACTIVE".equalsIgnoreCase(selected.getStatus()) ? "INACTIVE" : "ACTIVE";
        String prompt = "Are you sure you want to set " + selected.getUsername() + " to " + newStatus + "?";

        if (AlertUtil.confirm("Change Staff Status", prompt)) {
            try {
                selected.setStatus(newStatus);
                userDAO.update(selected);
                loadUsers();
                populateForm(selected);
                AlertUtil.info("Status Changed", "Account status is now " + newStatus);
            } catch (Exception ex) {
                AlertUtil.error("Error", "Could not update status: " + ex.getMessage());
            }
        }
    }

    @FXML
    public void handleClear(ActionEvent event) {
        idField.clear();
        nameField.clear();
        usernameField.clear();
        passwordField.clear();
        roleCombo.setValue("CASHIER");
        statusCombo.setValue("ACTIVE");
        userTable.getSelectionModel().clearSelection();
    }
}
