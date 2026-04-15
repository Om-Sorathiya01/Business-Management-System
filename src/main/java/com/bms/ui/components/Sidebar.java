package com.bms.ui.components;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Sidebar extends VBox {

    private final List<Button> navButtons = new ArrayList<>();

    public Sidebar(String[] icons, String[] labels, Consumer<Integer> onNav, Runnable onLogout) {
        getStyleClass().add("sidebar");

        // Logo
        Label logo = new Label("MB");
        logo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #8B5CF6; " +
                "-fx-padding: 10 0 20 0;");
        getChildren().add(logo);

        // Nav buttons
        for (int i = 0; i < icons.length; i++) {
            final int index = i;
            Button btn = new Button(icons[i]);
            btn.getStyleClass().add("sidebar-btn");
            btn.setTooltip(new Tooltip(labels[i]));
            btn.setOnAction(e -> {
                setActive(index);
                onNav.accept(index);
            });
            navButtons.add(btn);
            getChildren().add(btn);
        }

        // Spacer
        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        getChildren().add(spacer);

        // Bottom: Logout
        Button logoutBtn = new Button("⏻");
        logoutBtn.getStyleClass().add("sidebar-btn");
        logoutBtn.setTooltip(new Tooltip("Logout"));
        logoutBtn.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 16px;");
        logoutBtn.setOnAction(e -> onLogout.run());
        getChildren().add(logoutBtn);

        // Default active
        if (!navButtons.isEmpty()) setActive(0);
    }

    public void setActive(int index) {
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).getStyleClass().removeAll("sidebar-btn-active");
        }
        if (index >= 0 && index < navButtons.size()) {
            navButtons.get(index).getStyleClass().add("sidebar-btn-active");
        }
    }
}