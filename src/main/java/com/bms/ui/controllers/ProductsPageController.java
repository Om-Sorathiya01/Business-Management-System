package com.bms.ui.controllers;

import com.bms.model.Product;
import com.bms.service.ProductService;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ProductsPageController {

    public static VBox build() {
        ProductService productService = new ProductService();

        VBox page = new VBox(24);
        page.getStyleClass().add("content-area");

        Label title = new Label("Products / Inventory");
        title.getStyleClass().add("section-title");

        // Table
        TableView<Product> table = new TableView<>();
        table.getStyleClass().add("table-dark");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()).asObject());
        idCol.setMaxWidth(60);

        TableColumn<Product, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<Product, Double> priceCol = new TableColumn<>("Price (₹)");
        priceCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrice()).asObject());
        priceCol.setMaxWidth(120);

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStock()).asObject());
        stockCol.setMaxWidth(100);
        stockCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(String.valueOf(item));
                setStyle(item < 10 ? "-fx-text-fill: #F59E0B; -fx-font-weight: bold;" : "-fx-text-fill: #22C55E;");
            }
        });

        TableColumn<Product, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setMinWidth(180);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button editBtn = new Button("Edit");
            final Button delBtn = new Button("Delete");
            final HBox box = new HBox(8, editBtn, delBtn);
            {
                editBtn.getStyleClass().add("btn-secondary");
                editBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4 12 4 12; -fx-background-color: #222222; " +
                        "-fx-text-fill: white; -fx-background-radius: 6px; -fx-cursor: hand;");
                delBtn.getStyleClass().add("btn-danger");

                editBtn.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    showEditDialog(p, productService, table);
                });
                delBtn.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Delete \"" + p.getName() + "\"?", ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText(null);
                    confirm.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.YES) {
                            try {
                                productService.deleteProduct(p.getId());
                                table.setItems(FXCollections.observableArrayList(productService.getAllProducts()));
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

        table.getColumns().addAll(idCol, nameCol, priceCol, stockCol, actionCol);
        table.setItems(FXCollections.observableArrayList(productService.getAllProducts()));

        // Add product form
        VBox formCard = new VBox(16);
        formCard.getStyleClass().add("card");
        Label formTitle = new Label("Add New Product");
        formTitle.getStyleClass().add("card-title");

        HBox formRow = new HBox(12);
        formRow.setAlignment(Pos.CENTER_LEFT);

        TextField nameField = new TextField();
        nameField.setPromptText("Product name");
        nameField.getStyleClass().add("text-field-dark");
        HBox.setHgrow(nameField, Priority.ALWAYS);

        TextField priceField = new TextField();
        priceField.setPromptText("Price (e.g. 299.99)");
        priceField.getStyleClass().add("text-field-dark");
        priceField.setPrefWidth(160);

        TextField stockField = new TextField();
        stockField.setPromptText("Stock qty");
        stockField.getStyleClass().add("text-field-dark");
        stockField.setPrefWidth(120);

        Button addBtn = new Button("Add Product");
        addBtn.getStyleClass().add("btn-primary");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        addBtn.setOnAction(e -> {
            try {
                String name = nameField.getText();
                double price = parseDouble(priceField.getText(), "Price");
                int stock = parseInt(stockField.getText(), "Stock");
                boolean ok = productService.addProduct(name, price, stock);
                if (ok) {
                    table.setItems(FXCollections.observableArrayList(productService.getAllProducts()));
                    nameField.clear(); priceField.clear(); stockField.clear();
                    errorLabel.setVisible(false);
                    errorLabel.setManaged(false);
                }
            } catch (IllegalArgumentException ex) {
                errorLabel.setText(ex.getMessage());
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
            }
        });

        formRow.getChildren().addAll(nameField, priceField, stockField, addBtn);
        formCard.getChildren().addAll(formTitle, formRow, errorLabel);

        VBox tableCard = new VBox(16);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        Label tableLabel = new Label("All Products");
        tableLabel.getStyleClass().add("card-title");
        tableCard.getChildren().addAll(tableLabel, table);

        page.getChildren().addAll(title, formCard, tableCard);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox wrapper = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private static void showEditDialog(Product p, ProductService service, TableView<Product> table) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Product");
        dialog.setHeaderText("Edit: " + p.getName());

        TextField nameField = new TextField(p.getName());
        nameField.getStyleClass().add("text-field-dark");
        TextField priceField = new TextField(String.valueOf(p.getPrice()));
        priceField.getStyleClass().add("text-field-dark");
        TextField stockField = new TextField(String.valueOf(p.getStock()));
        stockField.getStyleClass().add("text-field-dark");

        VBox content = new VBox(12,
                new Label("Name:"), nameField,
                new Label("Price:"), priceField,
                new Label("Stock:"), stockField);
        content.setStyle("-fx-padding: 16;");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setStyle("-fx-background-color: #181818;");

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    double price = parseDouble(priceField.getText(), "Price");
                    int stock = parseInt(stockField.getText(), "Stock");
                    service.updateProduct(p.getId(), nameField.getText(), price, stock);
                    table.setItems(FXCollections.observableArrayList(service.getAllProducts()));
                } catch (IllegalArgumentException ex) {
                    showError(ex.getMessage());
                }
            }
        });
    }

    private static double parseDouble(String val, String field) {
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }

    private static int parseInt(String val, String field) {
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a whole number.");
        }
    }

    private static void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}