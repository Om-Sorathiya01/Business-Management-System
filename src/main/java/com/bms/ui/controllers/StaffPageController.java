package com.bms.ui.controllers;

import com.bms.model.User;
import com.bms.service.UserService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class StaffPageController {

    public static VBox build() {
        UserService userService = new UserService();

        VBox page = new VBox(24);
        page.getStyleClass().add("content-area");

        Label title = new Label("Staff Management");
        title.getStyleClass().add("section-title");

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

        TableColumn<User, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setMinWidth(200);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button editBtn = new Button("Edit Role");
            final Button delBtn = new Button("Delete");
            final HBox box = new HBox(8, editBtn, delBtn);
            {
                editBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4 12 4 12; -fx-background-color: #222222; " +
                        "-fx-text-fill: white; -fx-background-radius: 6px; -fx-cursor: hand;");
                delBtn.getStyleClass().add("btn-danger");

                editBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    showEditDialog(u, userService, table);
                });

                delBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    if (u.getUsername().equals("owner")) {
                        showError("Cannot delete the default owner account.");
                        return;
                    }
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Delete user \"" + u.getUsername() + "\"?", ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText(null);
                    confirm.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.YES) {
                            try {
                                userService.deleteUser(u.getId());
                                table.setItems(FXCollections.observableArrayList(userService.getAllUsers()));
                            } catch (IllegalArgumentException ex) {
                                showError(ex.getMessage());
                            }
                        }
                    });
                });
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(idCol, nameCol, roleCol, actionCol);
        table.setItems(FXCollections.observableArrayList(userService.getAllUsers()));

        // Add staff form
        VBox formCard = new VBox(16);
        formCard.getStyleClass().add("card");
        Label formTitle = new Label("Add Staff Member");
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

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getStyleClass().add("combo-dark");
        roleCombo.getItems().addAll("STAFF", "CUSTOMER");
        roleCombo.setValue("STAFF");
        roleCombo.setPrefWidth(140);

        Button addBtn = new Button("Add User");
        addBtn.getStyleClass().add("btn-primary");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        addBtn.setOnAction(e -> {
            try {
                boolean ok = userService.addUser(
                        usernameField.getText(), passField.getText(), roleCombo.getValue());
                if (ok) {
                    table.setItems(FXCollections.observableArrayList(userService.getAllUsers()));
                    usernameField.clear(); passField.clear();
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

        formRow.getChildren().addAll(usernameField, passField, roleCombo, addBtn);
        formCard.getChildren().addAll(formTitle, formRow, errorLabel);

        VBox tableCard = new VBox(16);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        Label tableLabel = new Label("All Users");
        tableLabel.getStyleClass().add("card-title");
        tableCard.getChildren().addAll(tableLabel, table);

        page.getChildren().addAll(title, formCard, tableCard);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox wrapper = new VBox();
        wrapper.getChildren().add(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private static void showEditDialog(User u, UserService service, TableView<User> table) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit User");
        dialog.setHeaderText("Edit: " + u.getUsername());

        TextField nameField = new TextField(u.getUsername());
        nameField.getStyleClass().add("text-field-dark");

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("STAFF", "CUSTOMER");
        roleCombo.setValue(u.getRole());

        VBox content = new VBox(12,
                new Label("Username:"), nameField,
                new Label("Role:"), roleCombo);
        content.setStyle("-fx-padding: 16;");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setStyle("-fx-background-color: #181818;");

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    service.updateUser(u.getId(), nameField.getText(), roleCombo.getValue());
                    table.setItems(FXCollections.observableArrayList(service.getAllUsers()));
                } catch (IllegalArgumentException ex) {
                    showError(ex.getMessage());
                }
            }
        });
    }

    private static void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}