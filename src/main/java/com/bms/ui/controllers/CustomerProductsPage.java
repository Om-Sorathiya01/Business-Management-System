package com.bms.ui.controllers;

import com.bms.model.Product;
import com.bms.service.ProductService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class CustomerProductsPage {

    public static VBox build() {
        ProductService productService = new ProductService();

        VBox page = new VBox(24);
        page.getStyleClass().add("content-area");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Browse Products");
        title.getStyleClass().add("section-title");

        // Search bar
        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search products...");
        searchField.getStyleClass().add("text-field-dark");
        searchField.setPrefWidth(260);
        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(title, spacer, searchField);
        header.setSpacing(16);

        // Product grid
        FlowPane grid = new FlowPane();
        grid.setHgap(16);
        grid.setVgap(16);
        grid.setPrefWrapLength(900);

        Runnable loadProducts = () -> {
            grid.getChildren().clear();
            String query = searchField.getText().toLowerCase().trim();
            for (Product p : productService.getAllProducts()) {
                if (!query.isEmpty() && !p.getName().toLowerCase().contains(query)) continue;
                grid.getChildren().add(buildProductCard(p));
            }
            if (grid.getChildren().isEmpty()) {
                Label empty = new Label("No products found.");
                empty.getStyleClass().add("card-sub");
                grid.getChildren().add(empty);
            }
        };

        loadProducts.run();
        searchField.textProperty().addListener((obs, old, val) -> loadProducts.run());

        VBox gridCard = new VBox(16);
        gridCard.getStyleClass().add("card");
        Label gridTitle = new Label("Available Products");
        gridTitle.getStyleClass().add("card-title");
        gridCard.getChildren().addAll(gridTitle, grid);

        page.getChildren().addAll(header, gridCard);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox wrapper = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private static VBox buildProductCard(Product p) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #1E1E1E; -fx-background-radius: 14px; -fx-padding: 18;");
        card.setPrefWidth(200);
        card.setMaxWidth(200);

        Label nameLabel = new Label(p.getName());
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF; -fx-wrap-text: true;");
        nameLabel.setMaxWidth(164);

        Label priceLabel = new Label("₹" + String.format("%.2f", p.getPrice()));
        priceLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #8B5CF6;");

        boolean inStock = p.getStock() > 0;
        boolean lowStock = p.getStock() > 0 && p.getStock() < 10;

        Label stockLabel = new Label(inStock
                ? (lowStock ? "⚠ Low Stock: " + p.getStock() : "In Stock: " + p.getStock())
                : "Out of Stock");
        stockLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " +
                (inStock ? (lowStock ? "#F59E0B" : "#22C55E") : "#EF4444") + ";");

        Label idLabel = new Label("ID: " + p.getId());
        idLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #444444;");

        card.getChildren().addAll(nameLabel, priceLabel, stockLabel, idLabel);
        return card;
    }
}