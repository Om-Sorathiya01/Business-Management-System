package com.bms.ui.controllers;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class LandingController {

    public static void show(Stage stage) {
        // Left — brand panel
        VBox leftPanel = new VBox(20);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setStyle("-fx-background-color:#2563EB;");
        leftPanel.setPrefWidth(460);
        leftPanel.setPadding(new Insets(60));

        // Decorative circles
        StackPane deco = new StackPane();
        deco.setPrefSize(200, 200);
        String[] colors = {"rgba(255,255,255,0.08)","rgba(255,255,255,0.12)","rgba(255,255,255,0.20)"};
        int[] radii = {95, 65, 38};
        for (int i = 0; i < 3; i++) {
            Circle c = new Circle(radii[i]);
            c.setStroke(Color.web(colors[i]));
            c.setFill(Color.TRANSPARENT);
            c.setStrokeWidth(1.5);
            deco.getChildren().add(c);
        }
        Label centerIcon = new Label("◈");
        centerIcon.setStyle("-fx-font-size:32px;-fx-text-fill:rgba(255,255,255,0.9);");
        deco.getChildren().add(centerIcon);

        Label brandName = new Label("MyBusiness");
        brandName.setStyle("-fx-font-size:32px;-fx-font-weight:bold;-fx-text-fill:#FFFFFF;");
        Label tagline = new Label("Business Management Platform");
        tagline.setStyle("-fx-font-size:14px;-fx-text-fill:rgba(255,255,255,0.7);");

        // Feature pills
        HBox featurePills = new HBox(8);
        featurePills.setAlignment(Pos.CENTER);
        for (String f : new String[]{"Analytics","Payments","Inventory"}) {
            Label pill = new Label(f);
            pill.setStyle("-fx-background-color:rgba(255,255,255,0.15);-fx-text-fill:#FFFFFF;" +
                    "-fx-background-radius:20px;-fx-padding:4 14 4 14;-fx-font-size:11px;-fx-font-weight:bold;");
            featurePills.getChildren().add(pill);
        }

        // Stats preview
        HBox statsPreview = new HBox(20);
        statsPreview.setAlignment(Pos.CENTER);
        statsPreview.setPadding(new Insets(20, 0, 0, 0));
        for (String[] stat : new String[][]{{"Orders","◎"},{"Revenue","◈"},{"Growth","▣"}}) {
            VBox sv = new VBox(4); sv.setAlignment(Pos.CENTER);
            Label si = new Label(stat[1]); si.setStyle("-fx-font-size:22px;-fx-text-fill:rgba(255,255,255,0.8);");
            Label sl = new Label(stat[0]); sl.setStyle("-fx-font-size:11px;-fx-text-fill:rgba(255,255,255,0.5);");
            sv.getChildren().addAll(si, sl);
            statsPreview.getChildren().add(sv);
        }

        leftPanel.getChildren().addAll(deco, brandName, tagline, featurePills, statsPreview);

        // Right — cards
        VBox rightPanel = new VBox(16);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setStyle("-fx-background-color:#F4F6FA;");
        rightPanel.setPadding(new Insets(50, 50, 50, 40));
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        Label headL = new Label("Welcome Back");
        headL.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        Label subL = new Label("Select your role to continue");
        subL.setStyle("-fx-font-size:13px;-fx-text-fill:#9CA3AF;");
        VBox headBox = new VBox(6, headL, subL);

        // Cards
        VBox custSignup  = card("◈", "Customer Sign Up",  "New here? Create a free customer account",  "#2563EB", "#EEF2FF", "#BFDBFE");
        VBox custLogin   = card("◉", "Customer Login",    "Browse products & place orders",             "#10B981", "#ECFDF5", "#A7F3D0");
        VBox staffSignup = card("◆", "Staff Sign Up",     "New staff member? Register here",            "#0EA5E9", "#F0F9FF", "#BAE6FD");
        VBox staffLogin  = card("◇", "Staff Login",       "Manage orders & inventory",                  "#0EA5E9", "#F0F9FF", "#BAE6FD");
        VBox ownerLogin  = card("✦", "Owner Login",       "Full access — dashboard, analytics & team management", "#F59E0B", "#FFF7ED", "#FDE68A");

        custSignup.setOnMouseClicked(e  -> SignUpController.show(stage, "CUSTOMER"));
        custLogin.setOnMouseClicked(e   -> RoleLoginController.show(stage, "CUSTOMER"));
        staffSignup.setOnMouseClicked(e -> SignUpController.show(stage, "STAFF"));
        staffLogin.setOnMouseClicked(e  -> RoleLoginController.show(stage, "STAFF"));
        ownerLogin.setOnMouseClicked(e  -> RoleLoginController.show(stage, "OWNER"));
        ownerLogin.setMaxWidth(Double.MAX_VALUE);

        HBox row1 = new HBox(12, custSignup, custLogin);
        HBox row2 = new HBox(12, staffSignup, staffLogin);
        for (javafx.scene.Node n : row1.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        for (javafx.scene.Node n : row2.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        rightPanel.getChildren().addAll(headBox, row1, row2, ownerLogin);

        HBox root = new HBox(leftPanel, rightPanel);
        root.setStyle("-fx-background-color:#F4F6FA;");

        Scene scene = new Scene(root, 1280, 780);
        scene.getStylesheets().add(LandingController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("MyBusiness");
        stage.show();
    }

    private static VBox card(String icon, String title, String subtitle,
                             String color, String bg, String border) {
        VBox c = new VBox(10);
        c.setStyle("-fx-background-color:"+bg+";-fx-background-radius:14px;-fx-padding:20;-fx-cursor:hand;" +
                "-fx-border-color:"+bg+";-fx-border-radius:14px;-fx-border-width:1.5px;");
        c.setMinHeight(108);
        Label il = new Label(icon); il.setStyle("-fx-font-size:22px;-fx-text-fill:"+color+";");
        Label tl = new Label(title); tl.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:"+color+";");
        Label sl = new Label(subtitle); sl.setStyle("-fx-font-size:11px;-fx-text-fill:#9CA3AF;-fx-wrap-text:true;");
        sl.setMaxWidth(Double.MAX_VALUE);
        c.getChildren().addAll(il, tl, sl);
        String hover = "-fx-background-color:"+bg+";-fx-background-radius:14px;-fx-padding:20;-fx-cursor:hand;" +
                "-fx-border-color:"+border+";-fx-border-radius:14px;-fx-border-width:1.5px;" +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.10),12,0,0,3);";
        String normal= "-fx-background-color:"+bg+";-fx-background-radius:14px;-fx-padding:20;-fx-cursor:hand;" +
                "-fx-border-color:"+bg+";-fx-border-radius:14px;-fx-border-width:1.5px;";
        c.setOnMouseEntered(e -> c.setStyle(hover));
        c.setOnMouseExited(e  -> c.setStyle(normal));
        return c;
    }
}