package com.deardaughtercafe;

import com.deardaughtercafe.util.ViewNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Dear Daughter Café");
        ViewNavigator.showLogin(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
