package com.bms.ui.controllers;

import com.bms.model.Product;
import com.bms.service.OrderService;
import com.bms.service.PaymentService;
import com.bms.service.ProductService;
import com.bms.ui.Session;
import com.bms.ui.components.Sidebar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class CustomerDashboardController {

    private static Stage stage;
    private static BorderPane root;

    public static void show(Stage s) {
        stage = s;
        String[] icons  = {"⊞", "◈", "◎", "💬", "◉"};
        String[] labels = {"Dashboard", "Products", "My Orders", "Chat", "Profile"};

        Sidebar sidebar = new Sidebar(icons, labels,
                i -> navigate(i),
                () -> { Session.logout(); LandingController.show(stage); });

        root = new BorderPane();
        root.setLeft(sidebar);
        root.setStyle("-fx-background-color:#F4F6FA;");
        root.setCenter(buildHome());

        Scene scene = new Scene(root, 1280, 780);
        scene.getStylesheets().add(CustomerDashboardController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("MyBusiness — " + Session.getCurrentUser().getUsername());
        stage.show();
    }

    private static void navigate(int i) {
        switch (i) {
            case 0 -> root.setCenter(buildHome());
            case 1 -> root.setCenter(CustomerProductsPage.build());
            case 2 -> root.setCenter(OrdersPageController.buildCustomer());
            case 3 -> root.setCenter(ChatPageController.buildCustomer());
            case 4 -> root.setCenter(buildProfile());
        }
    }

    private static ScrollPane buildHome() {
        OrderService os   = new OrderService();
        ProductService ps = new ProductService();
        PaymentService pay= new PaymentService();
        int custId = Session.getCurrentUser().getId();
        int myOrders   = os.getOrdersByCustomer(custId).size();
        int paidOrders = pay.getPaymentsByCustomer(custId).size();
        int unpaid     = myOrders - paidOrders;
        List<Product> products = ps.getAllProducts();

        VBox page = new VBox(22); page.getStyleClass().add("content-area");

        // Top bar
        HBox topBar = new HBox(14); topBar.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2);
        Label pageTitle = new Label("My Dashboard");
        pageTitle.getStyleClass().add("section-title");
        Label pageSub = new Label("Welcome back, " + Session.getCurrentUser().getUsername() + " 👋");
        pageSub.getStyleClass().add("section-subtitle");
        titleBox.getChildren().addAll(pageTitle, pageSub);
        HBox sp = new HBox(); HBox.setHgrow(sp, Priority.ALWAYS);
        HBox chip = userChip();
        topBar.getChildren().addAll(titleBox, sp, chip);

        // Stat cards
        HBox statsRow = new HBox(14);
        statsRow.getChildren().addAll(
                statCard("◎", String.valueOf(myOrders),   "My Orders",       "#2563EB", "icon-box-blue"),
                statCard("✓", String.valueOf(paidOrders), "Paid",            "#10B981", "icon-box-green"),
                statCard("⏳", String.valueOf(unpaid),    "Awaiting Payment","#D97706", "icon-box-orange"),
                statCard("▣", String.valueOf(products.size()), "Products Available","#8B5CF6","icon-box-purple")
        );
        for (javafx.scene.Node n : statsRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Quick action cards
        VBox quickCard = new VBox(14); quickCard.getStyleClass().add("card");
        Label quickTitle = new Label("Quick Actions"); quickTitle.getStyleClass().add("card-title");

        HBox actions = new HBox(12);
        Button browseBtn = makeActionBtn("◈ Browse Products",  "#EEF2FF", "#2563EB");
        Button orderBtn  = makeActionBtn("◎ Place an Order",   "#ECFDF5", "#10B981");
        Button payBtn    = makeActionBtn("✓ Make a Payment",   "#FEF3C7", "#D97706");
        Button receiptBtn= makeActionBtn("⬇ Download Receipt", "#EDE9FE", "#7C3AED");
        Button chatBtn   = makeActionBtn("💬 Chat with Owner",  "#ECFDF5", "#059669");

        browseBtn.setOnAction(e  -> navigate(1));
        orderBtn.setOnAction(e   -> navigate(2));
        payBtn.setOnAction(e     -> navigate(2));
        receiptBtn.setOnAction(e -> navigate(2));
        chatBtn.setOnAction(e    -> navigate(3));
        HBox.setHgrow(browseBtn, Priority.ALWAYS); HBox.setHgrow(orderBtn,   Priority.ALWAYS);
        HBox.setHgrow(payBtn,    Priority.ALWAYS); HBox.setHgrow(receiptBtn, Priority.ALWAYS);
        HBox.setHgrow(chatBtn,   Priority.ALWAYS);
        actions.getChildren().addAll(browseBtn, orderBtn, payBtn, receiptBtn, chatBtn);
        quickCard.getChildren().addAll(quickTitle, actions);

        // Top products grid
        VBox prodsCard = new VBox(14); prodsCard.getStyleClass().add("card");
        Label prodsTitle = new Label("Available Products"); prodsTitle.getStyleClass().add("card-title");
        prodsCard.getChildren().add(prodsTitle);

        if (products.isEmpty()) {
            Label empty = new Label("No products available yet.");
            empty.getStyleClass().add("card-sub");
            prodsCard.getChildren().add(empty);
        } else {
            javafx.scene.layout.FlowPane grid = new javafx.scene.layout.FlowPane();
            grid.setHgap(12); grid.setVgap(12);
            for (Product p : products.stream().limit(8).toList()) {
                VBox pCard = new VBox(8);
                pCard.setStyle("-fx-background-color:#F9FAFB;-fx-background-radius:12px;-fx-padding:16;" +
                        "-fx-border-color:#E5E7EB;-fx-border-radius:12px;-fx-border-width:1px;");
                pCard.setPrefWidth(180);
                Label nameL = new Label(p.getName());
                nameL.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;-fx-wrap-text:true;");
                nameL.setMaxWidth(156);
                Label priceL = new Label("₹" + String.format("%.2f", p.getPrice()));
                priceL.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:#2563EB;");
                boolean inStock = p.getStock() > 0;
                boolean low = p.getStock() > 0 && p.getStock() < 10;
                String stockColor = inStock ? (low ? "#D97706" : "#059669") : "#DC2626";
                String stockText  = inStock ? (low ? "⚠ Low: "+p.getStock() : "In Stock: "+p.getStock()) : "Out of Stock";
                Label stockL = new Label(stockText);
                stockL.setStyle("-fx-font-size:11px;-fx-text-fill:"+stockColor+";-fx-font-weight:bold;");
                pCard.getChildren().addAll(nameL, priceL, stockL);
                grid.getChildren().add(pCard);
            }
            prodsCard.getChildren().add(grid);
        }

        // How it works card
        VBox howCard = new VBox(12); howCard.getStyleClass().add("card-purple");
        Label howTitle = new Label("How It Works"); howTitle.getStyleClass().add("card-title");
        HBox steps = new HBox(16);
        steps.getChildren().addAll(
                step("1", "Browse Products", "◈", "#2563EB"),
                step("2", "Place an Order",  "◎", "#10B981"),
                step("3", "Make Payment",    "✓", "#D97706"),
                step("4", "Get Receipt",     "⬇", "#7C3AED")
        );
        for (javafx.scene.Node n : steps.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        howCard.getChildren().addAll(howTitle, steps);

        page.getChildren().addAll(topBar, statsRow, quickCard, prodsCard, howCard);
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F4F6FA;");
        return scroll;
    }

    private static ScrollPane buildProfile() {
        VBox page = new VBox(22); page.getStyleClass().add("content-area");

        HBox topBar = new HBox(); topBar.setAlignment(Pos.CENTER_LEFT);
        Label pt = new Label("My Profile"); pt.getStyleClass().add("section-title");
        HBox sp = new HBox(); HBox.setHgrow(sp, Priority.ALWAYS);
        topBar.getChildren().addAll(pt, sp, userChip());

        VBox card = new VBox(20); card.getStyleClass().add("card"); card.setMaxWidth(460);

        // Avatar area
        StackPane avatar = new StackPane();
        javafx.scene.shape.Circle avatarBg = new javafx.scene.shape.Circle(36);
        avatarBg.setStyle("-fx-fill:#EEF2FF;");
        Label avatarInitial = new Label(Session.getCurrentUser().getUsername().substring(0,1).toUpperCase());
        avatarInitial.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:#2563EB;");
        avatar.getChildren().addAll(avatarBg, avatarInitial);

        VBox info = new VBox(16);
        info.getChildren().addAll(
                profileRow("Username",  Session.getCurrentUser().getUsername(), "#1A1D2E"),
                profileRow("Role",      "Customer",                             "#2563EB"),
                profileRow("Account ID","#" + Session.getCurrentUser().getId(), "#9CA3AF")
        );

        VBox avatarBox = new VBox(10, avatar); avatarBox.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().addAll(avatarBox, info);
        page.getChildren().addAll(topBar, card);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F4F6FA;");
        return scroll;
    }

    private static HBox profileRow(String label, String value, String valueColor) {
        HBox row = new HBox(16); row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 0, 10, 0));
        row.setStyle("-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;");
        Label ll = new Label(label); ll.setStyle("-fx-font-size:12px;-fx-text-fill:#9CA3AF;-fx-pref-width:100;");
        Label vl = new Label(value); vl.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:"+valueColor+";");
        row.getChildren().addAll(ll, vl); return row;
    }

    private static VBox step(String num, String label, String icon, String color) {
        VBox s = new VBox(8); s.setAlignment(Pos.CENTER);
        s.setStyle("-fx-background-color:#FFFFFF;-fx-background-radius:12px;-fx-padding:16;");
        Label numL = new Label(icon+" "+num); numL.setStyle("-fx-font-size:20px;-fx-text-fill:"+color+";-fx-font-weight:bold;");
        Label lblL = new Label(label); lblL.setStyle("-fx-font-size:12px;-fx-text-fill:#6B7280;-fx-font-weight:bold;-fx-alignment:center;");
        s.getChildren().addAll(numL, lblL); return s;
    }

    private static Button makeActionBtn(String text, String bg, String fg) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE); b.setPrefHeight(50);
        b.setStyle("-fx-background-color:"+bg+";-fx-text-fill:"+fg+";-fx-font-weight:bold;" +
                "-fx-font-size:13px;-fx-background-radius:12px;-fx-cursor:hand;-fx-alignment:center;");
        return b;
    }

    private static VBox statCard(String icon, String val, String lbl, String color, String boxStyle) {
        VBox card = new VBox(12); card.getStyleClass().add("card");
        Label iconLbl = new Label(icon); iconLbl.setStyle("-fx-font-size:18px;-fx-text-fill:"+color+";");
        StackPane iconBox = new StackPane(iconLbl); iconBox.getStyleClass().add(boxStyle);
        Label labelLbl = new Label(lbl); labelLbl.getStyleClass().add("card-sub");
        Label valLbl = new Label(val); valLbl.setStyle("-fx-font-size:26px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        HBox top = new HBox(10, iconBox, labelLbl); top.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().addAll(top, valLbl); return card;
    }

    private static HBox userChip() {
        HBox chip = new HBox(8); chip.getStyleClass().add("user-chip"); chip.setAlignment(Pos.CENTER);
        Label un = new Label(Session.getCurrentUser().getUsername()); un.getStyleClass().add("user-chip-name");
        Label ur = new Label("Customer"); ur.setStyle("-fx-font-size:11px;-fx-text-fill:#10B981;-fx-font-weight:bold;");
        chip.getChildren().addAll(un, ur); return chip;
    }
}