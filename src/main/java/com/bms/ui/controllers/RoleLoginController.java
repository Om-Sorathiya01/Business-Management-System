package com.bms.ui.controllers;

import com.bms.model.User;
import com.bms.service.UserService;
import com.bms.ui.Session;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class RoleLoginController {

    public static void show(Stage stage, String role) {
        UserService userService = new UserService();

        String color     = switch(role){ case "OWNER"->"#F59E0B"; case "STAFF"->"#0EA5E9"; default->"#10B981"; };
        String bgLight   = switch(role){ case "OWNER"->"#FFF7ED"; case "STAFF"->"#F0F9FF"; default->"#ECFDF5"; };
        String icon      = switch(role){ case "OWNER"->"✦";       case "STAFF"->"◇";       default->"◉"; };
        String roleLabel = switch(role){ case "OWNER"->"Owner";   case "STAFF"->"Staff";   default->"Customer"; };
        String leftBg    = switch(role){ case "OWNER"->"#F59E0B"; case "STAFF"->"#0EA5E9"; default->"#10B981"; };

        // Left brand panel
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
        Label cIcon = new Label(icon); cIcon.setStyle("-fx-font-size:36px;-fx-text-fill:rgba(255,255,255,0.9);");
        deco.getChildren().add(cIcon);

        Label brandName = new Label("MyBusiness");
        brandName.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:#FFFFFF;");
        Label roleTag = new Label(roleLabel + " Portal");
        roleTag.setStyle("-fx-font-size:14px;-fx-text-fill:rgba(255,255,255,0.75);");
        Label desc = new Label(switch(role){
            case "OWNER" -> "Full business control & analytics";
            case "STAFF" -> "Order management & inventory view";
            default      -> "Browse, order & track payments";
        });
        desc.setStyle("-fx-font-size:12px;-fx-text-fill:rgba(255,255,255,0.55);-fx-alignment:center;");
        desc.setWrapText(true); desc.setMaxWidth(260);
        leftPanel.getChildren().addAll(deco, brandName, roleTag, desc);

        // Right login card
        VBox card = new VBox(20);
        card.setStyle("-fx-background-color:#FFFFFF;-fx-background-radius:20px;-fx-padding:38;" +
                "-fx-pref-width:400px;-fx-max-width:400px;" +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.10),24,0,0,4);");

        Label title = new Label("Sign In");
        title.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        Label subtitle = new Label("Logging in as " + roleLabel);
        subtitle.setStyle("-fx-font-size:13px;-fx-text-fill:#9CA3AF;");

        Label userLabel = new Label("USERNAME"); userLabel.getStyleClass().add("login-label");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.getStyleClass().add("text-field-dark");

        Label passLabel = new Label("PASSWORD"); passLabel.getStyleClass().add("login-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("text-field-dark");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("login-error");
        errorLabel.setVisible(false); errorLabel.setManaged(false);
        errorLabel.setWrapText(true); errorLabel.setMaxWidth(Double.MAX_VALUE);

        String btnColor = "OWNER".equals(role) ? "#000000" : "#FFFFFF";
        Button loginBtn = new Button("Sign In as " + roleLabel);
        loginBtn.setMaxWidth(Double.MAX_VALUE); loginBtn.setPrefHeight(46);
        loginBtn.setStyle("-fx-font-size:14px;-fx-background-color:"+color+";" +
                "-fx-text-fill:"+btnColor+";-fx-font-weight:bold;" +
                "-fx-background-radius:12px;-fx-cursor:hand;" +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.15),8,0,0,2);");

        Runnable doLogin = () -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter both username and password.");
                errorLabel.setVisible(true); errorLabel.setManaged(true); return;
            }
            try {
                User user = userService.login(username, password);
                if (user == null) {
                    errorLabel.setText("Invalid username or password. Please try again.");
                    errorLabel.setVisible(true); errorLabel.setManaged(true); return;
                }
                boolean allowed = switch(role){
                    case "OWNER"    -> "OWNER".equals(user.getRole());
                    case "STAFF"    -> "STAFF".equals(user.getRole());
                    case "CUSTOMER" -> "CUSTOMER".equals(user.getRole());
                    default -> false;
                };
                if (!allowed) {
                    errorLabel.setText("This is a \""+user.getRole()+"\" account. Please use the correct portal.");
                    errorLabel.setVisible(true); errorLabel.setManaged(true); return;
                }
                Session.setCurrentUser(user);
                errorLabel.setVisible(false); errorLabel.setManaged(false);
                switch(user.getRole()){
                    case "OWNER"    -> OwnerDashboardController.show(stage);
                    case "STAFF"    -> StaffDashboardController.show(stage);
                    case "CUSTOMER" -> CustomerDashboardController.show(stage);
                }
            } catch (Exception ex) {
                errorLabel.setText("Error: " + ex.getMessage());
                errorLabel.setVisible(true); errorLabel.setManaged(true);
            }
        };

        loginBtn.setOnAction(e -> doLogin.run());
        passwordField.setOnAction(e -> doLogin.run());

        Button backBtn = new Button("← Back to Home");
        backBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:#9CA3AF;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:0;");
        backBtn.setOnAction(e -> LandingController.show(stage));

        card.getChildren().addAll(
                new VBox(5, title, subtitle),
                new VBox(7, userLabel, usernameField),
                new VBox(7, passLabel, passwordField),
                errorLabel, loginBtn, backBtn);

        VBox rightWrapper = new VBox();
        rightWrapper.setAlignment(Pos.CENTER);
        rightWrapper.setStyle("-fx-background-color:#F4F6FA;");
        rightWrapper.setPadding(new Insets(0, 50, 0, 0));
        HBox.setHgrow(rightWrapper, Priority.ALWAYS);
        rightWrapper.getChildren().add(card);

        HBox root = new HBox(leftPanel, rightWrapper);
        root.setStyle("-fx-background-color:#F4F6FA;");

        Scene scene = new Scene(root, 1280, 780);
        scene.getStylesheets().add(RoleLoginController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("MyBusiness — " + roleLabel + " Login");
        stage.show();
    }
}