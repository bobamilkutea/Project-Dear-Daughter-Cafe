package com.deardaughtercafe.controller;

import com.deardaughtercafe.dao.UserDAO;
import com.deardaughtercafe.model.User;
import com.deardaughtercafe.util.RememberMeStore;
import com.deardaughtercafe.util.SessionManager;
import com.deardaughtercafe.util.ViewNavigator;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML
    private Text cafeTitleText;

    @FXML
    private Label welcomeLabel;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private CheckBox rememberCheck;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    @FXML
    private Button exitButton;

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        String savedUser = RememberMeStore.load();
        if (savedUser != null && !savedUser.isBlank()) {
            usernameField.setText(savedUser);
            rememberCheck.setSelected(true);
            Platform.runLater(() -> passwordField.requestFocus());
        }
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        errorLabel.setText("");
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText().trim() : "";

        if (username.isEmpty()) {
            errorLabel.setText("Please enter username.");
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            errorLabel.setText("Please enter password.");
            passwordField.requestFocus();
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                errorLabel.setText("Invalid username or password.");
                passwordField.clear();
                passwordField.requestFocus();
                return;
            }

            if (!user.isActive()) {
                errorLabel.setText("This account is currently inactive. Contact your administrator.");
                return;
            }

            // Save or clear remember me preference
            if (rememberCheck.isSelected()) {
                RememberMeStore.save(username);
            } else {
                RememberMeStore.clear();
            }

            // Establish active session
            SessionManager.setCurrentUser(user);

            // Open main interface
            Stage stage = (Stage) loginButton.getScene().getWindow();
            ViewNavigator.showMain(stage);

        } catch (SQLException ex) {
            errorLabel.setText("Database connection error: " + ex.getMessage());
            ex.printStackTrace();
        } catch (Exception ex) {
            errorLabel.setText("Login error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void handleExit(ActionEvent event) {
        Platform.exit();
        System.exit(0);
    }
}
