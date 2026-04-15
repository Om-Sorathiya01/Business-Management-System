package com.bms.ui.controllers;

import com.bms.model.Notification;
import com.bms.model.Order;
import com.bms.model.Product;
import com.bms.service.*;
import com.bms.service.ChatService;
import com.bms.ui.Session;
import com.bms.ui.components.Sidebar;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.*;

public class OwnerDashboardController {

    private static Stage stage;
    private static BorderPane root;

    public static void show(Stage s) {
        stage = s;
        String[] icons  = {"⊞", "◈", "▣", "◎", "◆", "🔔", "💬"};
        String[] labels = {"Dashboard","Customers","Products","Orders","Staff","Notifications","Chat"};

        Sidebar sidebar = new Sidebar(icons, labels,
                i -> navigate(i),
                () -> { Session.logout(); LandingController.show(stage); });

        root = new BorderPane();
        root.setLeft(sidebar);
        root.setStyle("-fx-background-color:#F4F6FA;");
        root.setCenter(buildDashboard());

        Scene scene = new Scene(root, 1280, 780);
        scene.getStylesheets().add(OwnerDashboardController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("MyBusiness — Owner Dashboard");
        stage.show();
    }

    private static void navigate(int i) {
        switch (i) {
            case 0 -> root.setCenter(buildDashboard());
            case 1 -> root.setCenter(CustomersPageController.build());
            case 2 -> root.setCenter(ProductsPageController.build());
            case 3 -> root.setCenter(OrdersPageController.buildOwner());
            case 4 -> root.setCenter(StaffPageController.build());
            case 5 -> root.setCenter(buildNotifications());
            case 6 -> root.setCenter(ChatPageController.buildOwner());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DASHBOARD — world map + stock trends at top, business stats below
    // ══════════════════════════════════════════════════════════════════════════
    private static ScrollPane buildDashboard() {
        OrderService os    = new OrderService();
        ProductService ps  = new ProductService();
        UserService us     = new UserService();
        PaymentService pay = new PaymentService();
        NotificationService ns = new NotificationService();

        List<Product> products = ps.getAllProducts();
        int customers = us.getCustomerCount();
        int prodCount = ps.getTotalProductsCount();
        int orders    = os.getTotalOrdersCount();
        double revenue= pay.getTotalRevenue();
        int notifs    = ns.getUnreadCount();

        VBox page = new VBox(24);
        page.getStyleClass().add("content-area");

        // ── Top bar ──
        HBox topBar = new HBox(14); topBar.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2);
        Label pageTitle = new Label("Overview");
        pageTitle.getStyleClass().add("section-title");
        Label pageSub = new Label("Your business at a glance");
        pageSub.getStyleClass().add("section-subtitle");
        titleBox.getChildren().addAll(pageTitle, pageSub);
        HBox sp0 = new HBox(); HBox.setHgrow(sp0, Priority.ALWAYS);

        // Notification bell
        Button bellBtn = new Button("🔔 " + (notifs > 0 ? notifs + " new" : ""));
        bellBtn.setStyle(notifs > 0
                ? "-fx-background-color:#FEF3C7;-fx-text-fill:#D97706;-fx-font-weight:bold;" +
                "-fx-background-radius:20px;-fx-padding:6 14 6 14;-fx-cursor:hand;-fx-font-size:12px;"
                : "-fx-background-color:#F3F4F6;-fx-text-fill:#9CA3AF;" +
                "-fx-background-radius:20px;-fx-padding:6 14 6 14;-fx-cursor:hand;-fx-font-size:12px;");
        bellBtn.setOnAction(e -> { navigate(5); });

        HBox chip = userChip("Owner", "#2563EB");
        topBar.getChildren().addAll(titleBox, sp0, bellBtn, chip);

        // ── SECTION 1: World Demand + Stock Trends (top) ──
        Label worldLabel = new Label("Global Demand & Stock Intelligence");
        worldLabel.getStyleClass().add("card-title");
        worldLabel.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;" +
                "-fx-padding:0 0 0 0;");

        HBox intelligenceRow = new HBox(16);

        // World demand map
        VBox mapCard = new VBox(12); mapCard.getStyleClass().add("card");
        HBox mapHeader = new HBox(10); mapHeader.setAlignment(Pos.CENTER_LEFT);
        Label mapTitle = new Label("Global Product Demand");
        mapTitle.getStyleClass().add("card-title");
        HBox mapSp = new HBox(); HBox.setHgrow(mapSp, Priority.ALWAYS);
        ComboBox<Product> mapPicker = productPicker(products);
        mapHeader.getChildren().addAll(mapTitle, mapSp, mapPicker);

        Canvas mapCanvas = new Canvas(520, 280);
        StackPane mapWrap = new StackPane(mapCanvas);
        mapWrap.setStyle("-fx-background-color:#EEF2FF;-fx-background-radius:10px;");

        Runnable drawMap = () -> {
            Product sel = mapPicker.getValue();
            drawWorldMap(mapCanvas, sel);
        };
        mapPicker.setOnAction(e -> drawMap.run());
        if (!products.isEmpty()) { mapPicker.setValue(products.get(0)); Platform.runLater(drawMap); }
        else {
            GraphicsContext gc = mapCanvas.getGraphicsContext2D();
            gc.setFill(Color.web("#EEF2FF")); gc.fillRect(0,0,520,280);
            gc.setFill(Color.web("#9CA3AF")); gc.setFont(Font.font(13));
            gc.fillText("Add products to see demand map", 130, 140);
        }

        // Legend
        HBox legRow = new HBox(12); legRow.setAlignment(Pos.CENTER_LEFT);
        legRow.getChildren().addAll(
                legDot("#EF4444","High Demand"),
                legDot("#F59E0B","Medium"),
                legDot("#10B981","Low"));
        mapCard.getChildren().addAll(mapHeader, mapWrap, legRow);
        HBox.setHgrow(mapCard, Priority.ALWAYS);

        // Stock trends
        VBox trendCard = new VBox(12); trendCard.getStyleClass().add("card");
        trendCard.setPrefWidth(320);
        HBox trendHeader = new HBox(10); trendHeader.setAlignment(Pos.CENTER_LEFT);
        Label trendTitle2 = new Label("Stock Trend");
        trendTitle2.getStyleClass().add("card-title");
        HBox trendSp = new HBox(); HBox.setHgrow(trendSp, Priority.ALWAYS);
        ComboBox<Product> trendPicker = productPicker(products);
        trendHeader.getChildren().addAll(trendTitle2, trendSp, trendPicker);

        CategoryAxis tx = new CategoryAxis(); NumberAxis ty = new NumberAxis();
        ty.setLabel("Units");
        LineChart<String,Number> trendChart = new LineChart<>(tx, ty);
        trendChart.setLegendVisible(false); trendChart.setAnimated(true);
        trendChart.setPrefHeight(220); trendChart.setCreateSymbols(true);

        Runnable updateTrend = () -> {
            trendChart.getData().clear();
            Product sel = trendPicker.getValue();
            if (sel == null) return;
            XYChart.Series<String,Number> series = new XYChart.Series<>();
            Random rng = new Random(sel.getId() * 31L + sel.getName().hashCode());
            int cur = sel.getStock();
            String[] weeks = {"6w","5w","4w","3w","2w","1w","Now"};
            int[] pts = new int[7]; pts[6] = cur;
            for (int i = 5; i >= 0; i--) {
                pts[i] = Math.max(0, pts[i+1] + rng.nextInt(Math.max(1, cur/3+5)));
            }
            for (int i = 0; i < 7; i++) series.getData().add(new XYChart.Data<>(weeks[i], pts[i]));
            trendChart.getData().add(series);
        };
        trendPicker.setOnAction(e -> updateTrend.run());
        if (!products.isEmpty()) { trendPicker.setValue(products.get(0)); updateTrend.run(); }

        trendCard.getChildren().addAll(trendHeader, trendChart);
        intelligenceRow.getChildren().addAll(mapCard, trendCard);

        // ── SECTION 2: Business Stats (below map) ──
        Label bizLabel = new Label("Business Overview");
        bizLabel.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");

        // Hero stat cards row
        HBox heroRow = new HBox(14);
        heroRow.getChildren().addAll(
                heroCard("💰", String.format("₹%.0f", revenue), "Total Revenue",  "#2563EB", "icon-box-blue"),
                heroCard("◈",  String.valueOf(customers),       "Customers",      "#10B981", "icon-box-green"),
                heroCard("▣",  String.valueOf(prodCount),        "Products",       "#F59E0B", "icon-box-orange"),
                heroCard("◎",  String.valueOf(orders),           "Total Orders",   "#8B5CF6", "icon-box-purple")
        );
        for (javafx.scene.Node n : heroRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Charts row — orders line + pie
        HBox chartsRow = new HBox(14);

        // Line chart with real dates
        VBox lineCard = new VBox(12); lineCard.getStyleClass().add("card");
        HBox lineHead = new HBox(10); lineHead.setAlignment(Pos.CENTER_LEFT);
        Label lineLbl = new Label("Orders This Week"); lineLbl.getStyleClass().add("card-title");
        Label lineSubLbl = new Label("Daily order volume");
        lineSubLbl.setStyle("-fx-font-size:11px;-fx-text-fill:#9CA3AF;");
        lineHead.getChildren().addAll(new VBox(2, lineLbl, lineSubLbl));

        CategoryAxis lx = new CategoryAxis(); NumberAxis ly = new NumberAxis();
        LineChart<String,Number> lineChart = new LineChart<>(lx, ly);
        lineChart.setLegendVisible(false); lineChart.setAnimated(false);
        lineChart.setPrefHeight(190); lineChart.setCreateSymbols(true);
        XYChart.Series<String,Number> lSeries = new XYChart.Series<>();
        List<String[]> perDay = os.getOrdersPerDayLabeled();
        if (perDay.isEmpty()) {
            lSeries.getData().add(new XYChart.Data<>(
                    java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("MMM d")), 0));
        } else {
            for (String[] pt : perDay)
                lSeries.getData().add(new XYChart.Data<>(pt[0], Integer.parseInt(pt[1])));
        }
        lineChart.getData().add(lSeries);
        lineCard.getChildren().addAll(lineHead, lineChart);
        HBox.setHgrow(lineCard, Priority.ALWAYS);

        // Pie chart
        VBox pieCard = new VBox(12); pieCard.getStyleClass().add("card");
        pieCard.setPrefWidth(240); pieCard.setMaxWidth(240);
        Label pieLbl = new Label("Order Status"); pieLbl.getStyleClass().add("card-title");
        PieChart pie = new PieChart();
        pie.setLegendVisible(true); pie.setAnimated(false);
        pie.setPrefHeight(190); pie.setLabelsVisible(false);
        List<Order> all = os.getAllOrders();
        long comp = all.stream().filter(o->"COMPLETED".equals(o.getStatus())).count();
        long pend = all.stream().filter(o->"PENDING".equals(o.getStatus())).count();
        long canc = all.stream().filter(o->"CANCELLED".equals(o.getStatus())).count();
        long proc = all.stream().filter(o->"PROCESSING".equals(o.getStatus())).count();
        if (all.isEmpty()) pie.getData().add(new PieChart.Data("No Data",1));
        else {
            if (comp>0) pie.getData().add(new PieChart.Data("Done("+comp+")",comp));
            if (pend>0) pie.getData().add(new PieChart.Data("Pending("+pend+")",pend));
            if (canc>0) pie.getData().add(new PieChart.Data("Cancelled("+canc+")",canc));
            if (proc>0) pie.getData().add(new PieChart.Data("In Progress("+proc+")",proc));
        }
        pieCard.getChildren().addAll(pieLbl, pie);
        chartsRow.getChildren().addAll(lineCard, pieCard);

        // Recent orders
        VBox recentCard = new VBox(12); recentCard.getStyleClass().add("card");
        HBox recentHead = new HBox(10); recentHead.setAlignment(Pos.CENTER_LEFT);
        Label recLbl = new Label("Recent Orders"); recLbl.getStyleClass().add("card-title");
        HBox recSp = new HBox(); HBox.setHgrow(recSp, Priority.ALWAYS);
        Label recSubLbl = new Label("Latest activity");
        recSubLbl.setStyle("-fx-font-size:11px;-fx-text-fill:#9CA3AF;");
        recentHead.getChildren().addAll(recLbl, recSp, recSubLbl);
        recentCard.getChildren().add(recentHead);

        List<Order> recent = all.stream().limit(5).toList();
        if (recent.isEmpty()) {
            Label e = new Label("No orders yet."); e.getStyleClass().add("card-sub");
            recentCard.getChildren().add(e);
        } else {
            for (Order o : recent) {
                HBox row = new HBox(12); row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(8, 0, 8, 0));
                row.setStyle("-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;");
                // Icon box
                Label iconLbl = new Label("#" + o.getId());
                iconLbl.setStyle("-fx-background-color:#EEF2FF;-fx-background-radius:8px;" +
                        "-fx-padding:6 10 6 10;-fx-text-fill:#2563EB;-fx-font-weight:bold;-fx-font-size:11px;");
                VBox info = new VBox(2);
                Label custL = new Label("Customer #" + o.getCustomerId());
                custL.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
                Label prodL = new Label("Product #" + o.getProductId() + "  ×" + o.getQuantity());
                prodL.setStyle("-fx-font-size:11px;-fx-text-fill:#9CA3AF;");
                info.getChildren().addAll(custL, prodL);
                HBox rowSp = new HBox(); HBox.setHgrow(rowSp, Priority.ALWAYS);
                Label badge = new Label(o.getStatus()); badge.getStyleClass().add(bc(o.getStatus()));
                row.getChildren().addAll(iconLbl, info, rowSp, badge);
                recentCard.getChildren().add(row);
            }
        }

        page.getChildren().addAll(
                topBar,
                worldLabel, intelligenceRow,
                bizLabel, heroRow, chartsRow, recentCard
        );

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F4F6FA;");
        return scroll;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // NOTIFICATIONS — CRUD for owner to send to staff
    // ══════════════════════════════════════════════════════════════════════════
    private static ScrollPane buildNotifications() {
        NotificationService ns = new NotificationService();

        VBox page = new VBox(22); page.getStyleClass().add("content-area");

        HBox topBar = new HBox(14); topBar.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2);
        Label pageTitle = new Label("Staff Notifications");
        pageTitle.getStyleClass().add("section-title");
        Label pageSub = new Label("Send announcements and instructions to your staff team");
        pageSub.getStyleClass().add("section-subtitle");
        titleBox.getChildren().addAll(pageTitle, pageSub);
        HBox sp = new HBox(); HBox.setHgrow(sp, Priority.ALWAYS);
        topBar.getChildren().addAll(titleBox, sp, userChip("Owner", "#2563EB"));

        // Compose form
        VBox formCard = new VBox(16); formCard.getStyleClass().add("card");
        Label formTitle = new Label("Send New Notification");
        formTitle.getStyleClass().add("card-title");

        TextField titleField = new TextField();
        titleField.setPromptText("Notification title  e.g. 'Shift Change — Mon 9am'");
        titleField.getStyleClass().add("text-field-dark");

        TextArea bodyField = new TextArea();
        bodyField.setPromptText("Message body — instructions, updates, reminders...");
        bodyField.setStyle("-fx-background-color:#F9FAFB;-fx-text-fill:#1A1D2E;-fx-font-size:13px;" +
                "-fx-border-color:#E5E7EB;-fx-border-radius:10px;-fx-border-width:1.5px;" +
                "-fx-background-radius:10px;-fx-padding:10;");
        bodyField.setPrefRowCount(3);
        bodyField.setWrapText(true);

        Button sendBtn = new Button("Send to All Staff");
        sendBtn.getStyleClass().add("btn-primary");

        Label errL = errLabel(); Label okL = okLabel();

        // Notifications list (observable)
        VBox listCard = new VBox(14); listCard.getStyleClass().add("card");
        Label listTitle = new Label("Sent Notifications");
        listTitle.getStyleClass().add("card-title");
        VBox notifList = new VBox(10);

        Runnable refresh = () -> {
            notifList.getChildren().clear();
            List<Notification> notifs = ns.getAll();
            if (notifs.isEmpty()) {
                Label empty = new Label("No notifications sent yet.");
                empty.getStyleClass().add("card-sub");
                notifList.getChildren().add(empty);
            } else {
                for (Notification n : notifs) {
                    notifList.getChildren().add(buildNotifRow(n, ns, null));
                }
            }
        };
        refresh.run();

        sendBtn.setOnAction(e -> {
            errL.setVisible(false); errL.setManaged(false);
            okL.setVisible(false); okL.setManaged(false);
            try {
                boolean ok = ns.create(titleField.getText(), bodyField.getText(),
                        Session.getCurrentUser().getId());
                if (ok) {
                    showLabel(okL, "Notification sent to all staff!");
                    titleField.clear(); bodyField.clear();
                    refresh.run();
                }
            } catch (IllegalArgumentException ex) { showLabel(errL, ex.getMessage()); }
        });

        formCard.getChildren().addAll(formTitle,
                labeled("TITLE", titleField),
                labeled("MESSAGE", bodyField),
                errL, okL, sendBtn);

        listCard.getChildren().addAll(listTitle, notifList);
        page.getChildren().addAll(topBar, formCard, listCard);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F4F6FA;");
        return scroll;
    }

    private static HBox buildNotifRow(Notification n, NotificationService ns, Runnable refresh) {
        HBox row = new HBox(12); row.setAlignment(Pos.CENTER_LEFT);
        boolean deleted = n.isDeleted();
        boolean edited  = n.getEditedAt() != null;

        String borderColor = deleted ? "#FEE2E2" : "#F3F4F6";
        String bgColor     = deleted ? "#FFFBFB" : "#FFFFFF";
        row.setStyle("-fx-background-color:"+bgColor+";-fx-background-radius:12px;-fx-padding:14;" +
                "-fx-border-color:"+borderColor+";-fx-border-radius:12px;-fx-border-width:1px;");

        // Left: icon
        String iconBg = deleted ? "#FEE2E2" : "#FEF3C7";
        String icon   = deleted ? "🗑" : "🔔";
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-background-color:"+iconBg+";-fx-background-radius:10px;-fx-padding:8;-fx-font-size:18px;");

        // Middle: content
        VBox content = new VBox(4); HBox.setHgrow(content, Priority.ALWAYS);
        Label titleLbl = new Label(n.getTitle());
        titleLbl.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" +
                (deleted ? "#9CA3AF" : "#1A1D2E") + ";-fx-strikethrough:" + deleted + ";");
        Label bodyLbl  = new Label(n.getBody());
        bodyLbl.setStyle("-fx-font-size:12px;-fx-text-fill:" + (deleted ? "#D1D5DB" : "#6B7280") +
                ";-fx-wrap-text:true;-fx-strikethrough:" + deleted + ";");
        bodyLbl.setMaxWidth(500); bodyLbl.setWrapText(true);

        String createdStr = n.getCreatedAt() != null
                ? n.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm")) : "";
        HBox metaRow = new HBox(8); metaRow.setAlignment(Pos.CENTER_LEFT);
        Label timeLbl = new Label(createdStr);
        timeLbl.setStyle("-fx-font-size:10px;-fx-text-fill:#9CA3AF;");
        metaRow.getChildren().add(timeLbl);

        if (edited && !deleted) {
            String editedStr = n.getEditedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM · HH:mm"));
            Label editedBadge = new Label("Edited " + editedStr);
            editedBadge.setStyle("-fx-font-size:10px;-fx-text-fill:#2563EB;-fx-background-color:#EEF2FF;" +
                    "-fx-background-radius:20px;-fx-padding:2 8 2 8;");
            metaRow.getChildren().add(editedBadge);
        }
        if (deleted) {
            Label deletedBadge = new Label("Deleted");
            deletedBadge.setStyle("-fx-font-size:10px;-fx-text-fill:#DC2626;-fx-background-color:#FEE2E2;" +
                    "-fx-background-radius:20px;-fx-padding:2 8 2 8;");
            metaRow.getChildren().add(deletedBadge);
        }

        content.getChildren().addAll(titleLbl, bodyLbl, metaRow);

        // Right: action buttons (only for active notifications)
        if (!deleted) {
            Button editBtn = new Button("Edit");
            editBtn.setStyle("-fx-background-color:#EEF2FF;-fx-text-fill:#2563EB;-fx-font-size:11px;" +
                    "-fx-background-radius:8px;-fx-padding:5 12 5 12;-fx-cursor:hand;-fx-font-weight:bold;");
            Button delBtn = new Button("Delete");
            delBtn.setStyle("-fx-background-color:#FEE2E2;-fx-text-fill:#EF4444;-fx-font-weight:bold;" +
                    "-fx-font-size:11px;-fx-background-radius:8px;-fx-padding:5 12 5 12;-fx-cursor:hand;");

            editBtn.setOnAction(e -> showEditDialog(n, ns, refresh));
            delBtn.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "This notification will be marked as deleted but kept in history. Continue?",
                        ButtonType.YES, ButtonType.NO);
                confirm.setHeaderText("Delete Notification");
                confirm.showAndWait().ifPresent(bt -> {
                    if (bt == ButtonType.YES) { ns.delete(n.getId()); refresh.run(); }
                });
            });

            VBox buttons = new VBox(6, editBtn, delBtn); buttons.setAlignment(Pos.CENTER);
            row.getChildren().addAll(iconLbl, content, buttons);
        } else {
            row.getChildren().addAll(iconLbl, content);
        }
        return row;
    }

    private static void showEditDialog(Notification n, NotificationService ns, Runnable refresh) {
        javafx.stage.Stage d = new javafx.stage.Stage();
        d.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        d.setTitle("Edit Notification");
        d.setResizable(false);

        VBox root = new VBox(16);
        root.setStyle("-fx-background-color:#FFFFFF;-fx-padding:28;"); root.setPrefWidth(440);

        Label title = new Label("Edit Notification");
        title.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");

        TextField titleField = new TextField(n.getTitle()); titleField.getStyleClass().add("text-field-dark");
        TextArea bodyField = new TextArea(n.getBody());
        bodyField.setStyle("-fx-background-color:#F9FAFB;-fx-font-size:13px;-fx-border-color:#E5E7EB;" +
                "-fx-border-radius:10px;-fx-border-width:1.5px;-fx-background-radius:10px;-fx-padding:10;");
        bodyField.setPrefRowCount(4); bodyField.setWrapText(true);

        Label errL = errLabel();
        Button saveBtn = new Button("Save Changes"); saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:#9CA3AF;-fx-cursor:hand;");
        cancelBtn.setOnAction(e -> d.close());

        saveBtn.setOnAction(e -> {
            try {
                if (ns.update(n.getId(), titleField.getText(), bodyField.getText())) {
                    d.close(); refresh.run();
                }
            } catch (IllegalArgumentException ex) { showLabel(errL, ex.getMessage()); }
        });

        root.getChildren().addAll(title,
                labeled("TITLE", titleField),
                labeled("MESSAGE", bodyField),
                errL, saveBtn, cancelBtn);

        javafx.scene.Scene scene = new javafx.scene.Scene(root);
        scene.getStylesheets().add(OwnerDashboardController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        d.setScene(scene); d.showAndWait();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // WORLD MAP
    // ══════════════════════════════════════════════════════════════════════════
    private static void drawWorldMap(Canvas canvas, Product product) {
        double W = canvas.getWidth(), H = canvas.getHeight();
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.web("#EEF2FF")); gc.fillRect(0,0,W,H);

        // Grid
        gc.setStroke(Color.web("#C7D2FE",0.5)); gc.setLineWidth(0.4);
        for (int lon=-180; lon<=180; lon+=30) gc.strokeLine(lx(lon,W),0,lx(lon,W),H);
        for (int lat=-90;  lat<=90;  lat+=30) gc.strokeLine(0,ly(lat,H),W,ly(lat,H));

        // Continents
        gc.setFill(Color.web("#BFDBFE")); gc.setStroke(Color.web("#93C5FD")); gc.setLineWidth(0.8);

        poly(gc,W,H, new double[][]{{-168,72},{-140,70},{-130,55},{-125,49},{-95,49},{-82,47},{-70,45},{-55,47},{-60,64},{-68,70},{-80,73},{-120,72},{-140,75},{-168,72}});
        poly(gc,W,H, new double[][]{{-168,72},{-168,54},{-140,54},{-130,55},{-140,70},{-168,72}});
        poly(gc,W,H, new double[][]{{-117,30},{-95,15},{-83,8},{-77,8},{-80,10},{-85,20},{-95,22},{-105,25},{-117,30}});
        poly(gc,W,H, new double[][]{{-80,10},{-60,12},{-50,5},{-35,5},{-35,-10},{-40,-20},{-43,-23},{-50,-30},{-55,-35},{-65,-42},{-70,-50},{-68,-55},{-72,-50},{-75,-40},{-80,0},{-80,10}});
        poly(gc,W,H, new double[][]{{-10,36},{28,38},{30,42},{25,48},{10,55},{-2,51},{-5,48},{-10,44},{-10,36}});
        poly(gc,W,H, new double[][]{{5,55},{18,60},{20,65},{24,70},{15,70},{8,58},{5,55}});
        poly(gc,W,H, new double[][]{{-8,50},{0,51},{0,53},{-3,56},{-6,58},{-8,56},{-8,50}});
        poly(gc,W,H, new double[][]{{-18,16},{-10,36},{20,37},{38,22},{44,2},{42,-5},{38,-18},{35,-25},{28,-34},{18,-35},{10,-15},{0,-5},{-5,5},{-8,16},{-18,16}});
        poly(gc,W,H, new double[][]{{44,-12},{50,-16},{50,-25},{44,-25},{44,-12}});
        poly(gc,W,H, new double[][]{{28,70},{80,70},{140,70},{168,68},{168,58},{140,48},{135,40},{125,32},{100,15},{78,8},{58,22},{45,38},{38,38},{30,48},{28,55},{28,70}});
        poly(gc,W,H, new double[][]{{68,22},{80,8},{92,22},{80,28},{70,26},{68,22}});
        poly(gc,W,H, new double[][]{{100,20},{108,5},{105,2},{100,5},{100,20}});
        poly(gc,W,H, new double[][]{{130,32},{136,36},{138,42},{140,40},{136,34},{130,32}});
        poly(gc,W,H, new double[][]{{38,38},{58,22},{45,12},{38,22},{36,30},{38,38}});
        poly(gc,W,H, new double[][]{{114,-22},{138,-18},{148,-20},{150,-24},{152,-30},{148,-38},{142,-38},{130,-34},{116,-34},{114,-28},{114,-22}});
        poly(gc,W,H, new double[][]{{168,-46},{172,-42},{174,-38},{172,-36},{170,-40},{168,-46}});
        poly(gc,W,H, new double[][]{{-44,82},{-20,82},{-20,72},{-44,68},{-56,72},{-44,82}});

        if (product == null) return;
        Random rng = new Random(product.getId() * 127L + product.getName().hashCode() * 31L);

        double[][] cities = {
                {40.7,-74},{34,-118},{41.8,-87},{45.5,-73},{29.7,-95},{47.6,-122},{33.4,-112},{49.2,-123},
                {-23,-46},{-34,-58},{-12,-77},{4.7,-74},{-0.2,-78},{-33,-71},{-15,-47},
                {51.5,-0.1},{48.8,2.3},{52.5,13},{41.9,12.5},{40.4,-3.7},{59.9,10.7},{60,25},{55.7,37},{50.1,14.4},{47.5,19},
                {30,31},{-26,28},{6,3},{0,37},{-1.3,36.8},{33,-7},{14,-17},
                {39.9,116},{35.6,139},{1.3,103.8},{13.7,100.5},{22.3,114},{28.6,77},{19,73},{23,113},{37.5,127},{31,121},{24,39},{25,55},
                {-33.8,151},{-37.8,145},{-27.5,153}
        };

        for (double[] city : cities) {
            double x = lx(city[1], W), y = ly(city[0], H);
            int demand = rng.nextInt(100);
            double r = 5 + (demand/100.0)*16;
            double alpha = 0.55 + (demand/100.0)*0.35;

            Color dot;
            if (demand>=65) dot = Color.rgb(239,68,68,alpha);
            else if (demand>=35) dot = Color.rgb(245,158,11,alpha);
            else dot = Color.rgb(16,185,129,alpha);

            gc.setFill(Color.rgb((int)(dot.getRed()*255),(int)(dot.getGreen()*255),(int)(dot.getBlue()*255),0.15));
            gc.fillOval(x-r*2,y-r*2,r*4,r*4);
            gc.setFill(dot);
            gc.fillOval(x-r/2,y-r/2,r,r);
            gc.setFill(Color.rgb(255,255,255,0.8));
            gc.fillOval(x-1.5,y-1.5,3,3);
            if (demand>=70) {
                gc.setFill(Color.web("#1A1D2E",0.85));
                gc.setFont(Font.font("Segoe UI",FontWeight.BOLD,8));
                gc.fillText(demand+"%", x+r/2+2, y+4);
            }
        }

        gc.setFill(Color.web("#1A1D2E",0.8));
        gc.setFont(Font.font("Segoe UI",FontWeight.BOLD,12));
        gc.fillText("▸ " + product.getName(), 10, 18);
    }

    private static double lx(double lon, double W) { return (lon+180)/360.0*W; }
    private static double ly(double lat, double H) { return (90-lat)/180.0*H; }

    private static void poly(GraphicsContext gc, double W, double H, double[][] pts) {
        double[] xs = new double[pts.length], ys = new double[pts.length];
        for (int i=0;i<pts.length;i++){xs[i]=lx(pts[i][0],W);ys[i]=ly(pts[i][1],H);}
        gc.fillPolygon(xs,ys,pts.length); gc.strokePolygon(xs,ys,pts.length);
    }

    // ── UI helpers ────────────────────────────────────────────────────────────
    private static VBox heroCard(String icon, String value, String label, String color, String iconStyle) {
        VBox card = new VBox(14); card.getStyleClass().add("card");
        HBox top = new HBox(12); top.setAlignment(Pos.CENTER_LEFT);
        Label iconLbl = new Label(icon);
        iconLbl.getStyleClass().add(iconStyle);
        iconLbl.setStyle(iconLbl.getStyle()!=null?iconLbl.getStyle():"");
        iconLbl.setStyle("-fx-font-size:18px;-fx-text-fill:"+color+";-fx-background-radius:12px;-fx-padding:10;");
        // Inline icon box
        StackPane iconBox = new StackPane(iconLbl);
        iconBox.getStyleClass().add(iconStyle);
        Label labelLbl = new Label(label); labelLbl.getStyleClass().add("card-sub");
        top.getChildren().addAll(iconBox, labelLbl);
        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        card.getChildren().addAll(top, valLbl); return card;
    }

    private static ComboBox<Product> productPicker(List<Product> products) {
        ComboBox<Product> p = new ComboBox<>(); p.getStyleClass().add("combo-dark"); p.setPrefWidth(180);
        p.setCellFactory(lv->new ListCell<>(){@Override protected void updateItem(Product pr,boolean e){super.updateItem(pr,e);setText(e||pr==null?null:pr.getName());}});
        p.setButtonCell(new ListCell<>(){@Override protected void updateItem(Product pr,boolean e){super.updateItem(pr,e);setText(e||pr==null?null:pr.getName());}});
        if (!products.isEmpty()) p.getItems().addAll(products); else p.setPromptText("No products");
        return p;
    }

    private static HBox userChip(String role, String color) {
        HBox chip = new HBox(8); chip.getStyleClass().add("user-chip"); chip.setAlignment(Pos.CENTER);
        Label un = new Label(Session.getCurrentUser().getUsername()); un.getStyleClass().add("user-chip-name");
        Label ur = new Label(role); ur.setStyle("-fx-font-size:11px;-fx-text-fill:"+color+";-fx-font-weight:bold;");
        chip.getChildren().addAll(un, ur); return chip;
    }

    private static HBox legDot(String color, String lbl) {
        HBox r = new HBox(6); r.setAlignment(Pos.CENTER);
        javafx.scene.shape.Circle d = new javafx.scene.shape.Circle(5);
        d.setStyle("-fx-fill:"+color+";"); Label l = new Label(lbl);
        l.setStyle("-fx-font-size:11px;-fx-text-fill:#6B7280;");
        r.getChildren().addAll(d,l); return r;
    }

    private static VBox labeled(String lbl, javafx.scene.control.Control field) {
        Label l = new Label(lbl); l.getStyleClass().add("login-label");
        return new VBox(6, l, field);
    }

    private static Label errLabel() {
        Label l = new Label(); l.getStyleClass().add("login-error");
        l.setVisible(false); l.setManaged(false);
        l.setWrapText(true); l.setMaxWidth(Double.MAX_VALUE); return l;
    }

    private static Label okLabel() {
        Label l = new Label();
        l.setStyle("-fx-font-size:12px;-fx-text-fill:#059669;-fx-padding:8 12 8 12;" +
                "-fx-background-color:#D1FAE5;-fx-background-radius:8px;");
        l.setVisible(false); l.setManaged(false);
        l.setWrapText(true); l.setMaxWidth(Double.MAX_VALUE); return l;
    }

    private static void showLabel(Label l, String msg) { l.setText(msg); l.setVisible(true); l.setManaged(true); }

    private static String bc(String s) {
        return switch(s){case "COMPLETED"->"badge-completed";case "CANCELLED"->"badge-cancelled";
            case "PROCESSING"->"badge-processing";default->"badge-pending";};
    }
}