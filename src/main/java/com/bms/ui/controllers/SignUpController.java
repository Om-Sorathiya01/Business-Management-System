package com.bms.ui.controllers;

import com.bms.service.UserService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class SignUpController {

    public static void show(Stage stage, String role) {
        UserService userService = new UserService();

        String color     = "STAFF".equals(role) ? "#0EA5E9" : "#2563EB";
        String leftBg    = "STAFF".equals(role) ? "#0EA5E9" : "#2563EB";
        String icon      = "STAFF".equals(role) ? "◆" : "◈";
        String roleLabel = "STAFF".equals(role) ? "Staff" : "Customer";

        // Left panel
        VBox leftPanel = new VBox(20);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setStyle("-fx-background-color:"+leftBg+";");
        leftPanel.setPrefWidth(440);
        leftPanel.setPadding(new Insets(60));

        StackPane deco = new StackPane(); deco.setPrefSize(180,180);
        String[] alphas = {"rgba(255,255,255,0.08)","rgba(255,255,255,0.14)","rgba(255,255,255,0.22)"};
        for (int i=0,r=85;i<3;i++,r-=24){
            Circle c = new Circle(r); c.setStroke(Color.web(alphas[i]));
            c.setFill(Color.TRANSPARENT); c.setStrokeWidth(1.5); deco.getChildren().add(c);
        }
        Label cIcon = new Label(icon); cIcon.setStyle("-fx-font-size:32px;-fx-text-fill:rgba(255,255,255,0.9);");
        deco.getChildren().add(cIcon);

        Label brandName = new Label("MyBusiness");
        brandName.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:#FFFFFF;");
        Label roleTag = new Label("Join as " + roleLabel);
        roleTag.setStyle("-fx-font-size:14px;-fx-text-fill:rgba(255,255,255,0.75);");
        Label desc = new Label("STAFF".equals(role)
                ? "Create your staff account and start managing orders"
                : "Create your account and start shopping");
        desc.setStyle("-fx-font-size:12px;-fx-text-fill:rgba(255,255,255,0.55);");
        desc.setWrapText(true); desc.setMaxWidth(260);
        leftPanel.getChildren().addAll(deco, brandName, roleTag, desc);

        // Card
        VBox card = new VBox(18);
        card.setStyle("-fx-background-color:#FFFFFF;-fx-background-radius:20px;-fx-padding:36;" +
                "-fx-pref-width:400px;-fx-max-width:400px;" +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.10),24,0,0,4);");

        Label title = new Label("Create Account");
        title.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        Label subtitle = new Label("Register as " + roleLabel);
        subtitle.setStyle("-fx-font-size:13px;-fx-text-fill:#9CA3AF;");

        TextField usernameField = field("Username  (min 3 characters)");
        PasswordField passwordField = pass("Password  (min 4 characters)");
        PasswordField confirmField  = pass("Confirm your password");

        Label errL = errLabel();
        Label okL  = okLabel();

        Button registerBtn = new Button("Create " + roleLabel + " Account");
        registerBtn.setMaxWidth(Double.MAX_VALUE); registerBtn.setPrefHeight(46);
        registerBtn.setStyle("-fx-background-color:"+color+";-fx-text-fill:#FFFFFF;-fx-font-weight:bold;" +
                "-fx-font-size:14px;-fx-background-radius:12px;-fx-cursor:hand;");

        registerBtn.setOnAction(e -> {
            errL.setVisible(false); errL.setManaged(false);
            okL.setVisible(false);  okL.setManaged(false);
            String user = usernameField.getText().trim();
            String pw   = passwordField.getText().trim();
            String conf = confirmField.getText().trim();
            if (!pw.equals(conf)) { show(errL,"Passwords do not match."); return; }
            try {
                boolean ok = userService.addUser(user, pw, role);
                if (ok) {
                    show(okL, "Account created! You can now sign in as " + roleLabel + ".");
                    usernameField.clear(); passwordField.clear(); confirmField.clear();
                } else { show(errL, "Username already taken. Please choose another."); }
            } catch (IllegalArgumentException ex) { show(errL, ex.getMessage()); }
        });

        Button backBtn = new Button("← Back to Home");
        backBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:#9CA3AF;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:0;");
        backBtn.setOnAction(e -> LandingController.show(stage));

        card.getChildren().addAll(
                new VBox(5, title, subtitle),
                lbl("USERNAME", usernameField),
                lbl("PASSWORD", passwordField),
                lbl("CONFIRM PASSWORD", confirmField),
                errL, okL, registerBtn, backBtn);

        VBox rightWrapper = new VBox();
        rightWrapper.setAlignment(Pos.CENTER);
        rightWrapper.setStyle("-fx-background-color:#F4F6FA;");
        rightWrapper.setPadding(new Insets(0, 50, 0, 0));
        HBox.setHgrow(rightWrapper, Priority.ALWAYS);
        rightWrapper.getChildren().add(card);

        HBox root = new HBox(leftPanel, rightWrapper);
        root.setStyle("-fx-background-color:#F4F6FA;");

        Scene scene = new Scene(root, 1280, 780);
        scene.getStylesheets().add(SignUpController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("MyBusiness — Sign Up");
        stage.show();
    }

    private static TextField field(String p) {
        TextField f = new TextField(); f.setPromptText(p); f.getStyleClass().add("text-field-dark"); return f; }
    private static PasswordField pass(String p) {
        PasswordField f = new PasswordField(); f.setPromptText(p); f.getStyleClass().add("text-field-dark"); return f; }
    private static VBox lbl(String l, Control f) {
        Label ll = new Label(l); ll.getStyleClass().add("login-label"); return new VBox(6, ll, f); }
    private static Label errLabel() {
        Label l = new Label(); l.getStyleClass().add("login-error");
        l.setVisible(false); l.setManaged(false); l.setWrapText(true); l.setMaxWidth(Double.MAX_VALUE); return l; }
    private static Label okLabel() {
        Label l = new Label();
        l.setStyle("-fx-font-size:12px;-fx-text-fill:#059669;-fx-padding:8 12 8 12;-fx-background-color:#D1FAE5;-fx-background-radius:8px;");
        l.setVisible(false); l.setManaged(false); l.setWrapText(true); l.setMaxWidth(Double.MAX_VALUE); return l; }
    private static void show(Label l, String msg) { l.setText(msg); l.setVisible(true); l.setManaged(true); }
}