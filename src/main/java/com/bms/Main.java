package com.bms;

import com.bms.db.DatabaseConnection;
import com.bms.ui.controllers.LandingController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        DatabaseConnection.initializeDatabase();

        stage.initStyle(StageStyle.DECORATED);
        stage.setTitle("My Business");
        stage.setMinWidth(1200);
        stage.setMinHeight(750);

        LandingController.show(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}