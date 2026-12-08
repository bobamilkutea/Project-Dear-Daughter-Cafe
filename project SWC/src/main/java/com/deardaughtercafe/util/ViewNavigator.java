package com.deardaughtercafe.util;

import com.deardaughtercafe.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public final class ViewNavigator {
    private ViewNavigator() {
    }

    public static void showLogin(Stage stage) {
        load(stage, "/com/deardaughtercafe/fxml/Login.fxml", 1100, 720, false);
    }

    public static void showMain(Stage stage) {
        load(stage, "/com/deardaughtercafe/fxml/MainLayout.fxml", 1360, 820, true);
    }

    public static Parent loadView(String fxmlPath) {
        try {
            return FXMLLoader.load(App.class.getResource(fxmlPath));
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load view: " + fxmlPath, ex);
        }
    }

    private static void load(Stage stage, String fxmlPath, int width, int height, boolean maximized) {
        try {
            Parent root = FXMLLoader.load(App.class.getResource(fxmlPath));
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(App.class.getResource("/com/deardaughtercafe/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Dear Daughter Café");
            stage.setMinWidth(1100);
            stage.setMinHeight(720);
            stage.setMaximized(maximized);
            stage.show();
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to open screen: " + fxmlPath, ex);
        }
    }
}
