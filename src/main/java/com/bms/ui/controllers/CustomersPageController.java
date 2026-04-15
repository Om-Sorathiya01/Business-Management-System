package com.bms.ui.controllers;

import com.bms.model.User;
import com.bms.service.UserService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class CustomersPageController {

    public static VBox build() {
        UserService userService = new UserService();

        VBox page = new VBox(24);
        page.getStyleClass().add("content-area");

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Customers");
        title.getStyleClass().add("section-title");
        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(title, spacer);

        // Table
        TableView<User> table = new TableView<>();
        table.getStyleClass().add("table-dark");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()).asObject());
        idCol.setMaxWidth(60);

        TableColumn<User, String> nameCol = new TableColumn<>("Username");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRole()));
        roleCol.setMaxWidth(120);

        TableColumn<User, Void> actionCol = new TableColumn<>("Action");
        actionCol.setMaxWidth(100);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button del = new Button("Delete");
            {
                del.getStyleClass().add("btn-danger");
                del.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Delete customer \"" + u.getUsername() + "\"?",
                            ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText(null);
                    confirm.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.YES) {
                            try {
                                userService.deleteUser(u.getId());
                                table.setItems(FXCollections.observableArrayList(userService.getCustomers()));
                            } catch (IllegalArgumentException ex) {
                                showError(ex.getMessage());
                            }
                        }
                    });
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : del);
            }
        });

        table.getColumns().addAll(idCol, nameCol, roleCol, actionCol);
        table.setItems(FXCollections.observableArrayList(userService.getCustomers()));
        table.setStyle("-fx-background-color: transparent;");

        // Add Customer Form
        VBox formCard = new VBox(16);
        formCard.getStyleClass().add("card");

        Label formTitle = new Label("Add New Customer");
        formTitle.getStyleClass().add("card-title");

        HBox formRow = new HBox(12);
        formRow.setAlignment(Pos.CENTER_LEFT);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.getStyleClass().add("text-field-dark");
        HBox.setHgrow(usernameField, Priority.ALWAYS);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.getStyleClass().add("text-field-dark");
        HBox.setHgrow(passField, Priority.ALWAYS);

        Button addBtn = new Button("Add Customer");
        addBtn.getStyleClass().add("btn-primary");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        addBtn.setOnAction(e -> {
            try {
                boolean ok = userService.addUser(usernameField.getText(), passField.getText(), "CUSTOMER");
                if (ok) {
                    table.setItems(FXCollections.observableArrayList(userService.getCustomers()));
                    usernameField.clear();
                    passField.clear();
                    errorLabel.setVisible(false);
                    errorLabel.setManaged(false);
                } else {
                    errorLabel.setText("Username already exists.");
                    errorLabel.setVisible(true);
                    errorLabel.setManaged(true);
                }
            } catch (IllegalArgumentException ex) {
                errorLabel.setText(ex.getMessage());
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
            }
        });

        formRow.getChildren().addAll(usernameField, passField, addBtn);
        formCard.getChildren().addAll(formTitle, formRow, errorLabel);

        VBox tableCard = new VBox(16);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        Label tableTitle = new Label("All Customers");
        tableTitle.getStyleClass().add("card-title");
        tableCard.getChildren().addAll(tableTitle, table);

        page.getChildren().addAll(header, formCard, tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox wrapper = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private static void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}