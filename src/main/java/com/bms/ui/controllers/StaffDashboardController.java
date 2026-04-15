package com.bms.ui.controllers;

import com.bms.model.Notification;
import com.bms.model.Order;
import com.bms.model.Product;
import com.bms.service.NotificationService;
import com.bms.service.OrderService;
import com.bms.service.ProductService;
import com.bms.ui.Session;
import com.bms.ui.components.Sidebar;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

public class StaffDashboardController {

    private static Stage stage;
    private static BorderPane root;

    public static void show(Stage s) {
        stage = s;
        NotificationService ns = new NotificationService();
        int unread = ns.getUnreadCount();

        String bell = unread > 0 ? "🔔" : "🔕";
        String[] icons  = {"⊞", "▣", "◎", bell};
        String[] labels = {"Dashboard", "Products", "Orders", "Notifications" + (unread>0?" ("+unread+")":"")};

        Sidebar sidebar = new Sidebar(icons, labels,
                i -> navigate(i),
                () -> { Session.logout(); LandingController.show(stage); });

        root = new BorderPane();
        root.setLeft(sidebar);
        root.setStyle("-fx-background-color:#F4F6FA;");
        root.setCenter(buildHome());

        Scene scene = new Scene(root, 1280, 780);
        scene.getStylesheets().add(StaffDashboardController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("MyBusiness — Staff Portal");
        stage.show();
    }

    private static void navigate(int i) {
        switch (i) {
            case 0 -> root.setCenter(buildHome());
            case 1 -> root.setCenter(buildProducts());
            case 2 -> root.setCenter(buildOrders());
            case 3 -> root.setCenter(buildNotifications());
        }
    }

    // ── Home ──────────────────────────────────────────────────────────────────
    private static ScrollPane buildHome() {
        OrderService os   = new OrderService();
        ProductService ps = new ProductService();
        NotificationService ns = new NotificationService();

        int total   = os.getTotalOrdersCount();
        int pending = os.getPendingOrdersCount();
        int prods   = ps.getTotalProductsCount();
        int lowStock= ps.getLowStockCount();
        int unread  = ns.getUnreadCount();

        VBox page = new VBox(22); page.getStyleClass().add("content-area");

        // Top bar
        HBox topBar = new HBox(14); topBar.setAlignment(Pos.CENTER_LEFT);
        VBox tb = new VBox(2);
        Label pt = new Label("Staff Dashboard"); pt.getStyleClass().add("section-title");
        Label ps2 = new Label("Good to have you here, " + Session.getCurrentUser().getUsername());
        ps2.getStyleClass().add("section-subtitle");
        tb.getChildren().addAll(pt, ps2);
        HBox sp = new HBox(); HBox.setHgrow(sp, Priority.ALWAYS);
        HBox chip = userChip();
        topBar.getChildren().addAll(tb, sp, chip);

        // Stat cards
        HBox statsRow = new HBox(14);
        statsRow.getChildren().addAll(
                statCard("◎", String.valueOf(total),   "Total Orders",  "#2563EB", "icon-box-blue"),
                statCard("⏳", String.valueOf(pending), "Pending",       "#D97706", "icon-box-orange"),
                statCard("▣", String.valueOf(prods),   "Products",      "#10B981", "icon-box-green"),
                statCard("⚠", String.valueOf(lowStock),"Low Stock",     "#DC2626", "icon-box-red")
        );
        for (javafx.scene.Node n : statsRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Notifications preview
        VBox notifPreview = new VBox(12); notifPreview.getStyleClass().add("card");
        HBox notifHead = new HBox(10); notifHead.setAlignment(Pos.CENTER_LEFT);
        Label notifTitle = new Label("Latest Notifications from Owner");
        notifTitle.getStyleClass().add("card-title");
        HBox nsp = new HBox(); HBox.setHgrow(nsp, Priority.ALWAYS);
        Button viewAll = new Button("View All");
        viewAll.setStyle("-fx-background-color:#EEF2FF;-fx-text-fill:#2563EB;-fx-font-size:12px;" +
                "-fx-background-radius:8px;-fx-padding:5 14 5 14;-fx-cursor:hand;-fx-font-weight:bold;");
        viewAll.setOnAction(e -> navigate(3));
        if (unread > 0) {
            Label unreadBadge = new Label(unread + " unread");
            unreadBadge.setStyle("-fx-background-color:#FEF3C7;-fx-text-fill:#D97706;-fx-font-size:10px;" +
                    "-fx-background-radius:20px;-fx-padding:3 10 3 10;-fx-font-weight:bold;");
            notifHead.getChildren().addAll(notifTitle, nsp, unreadBadge, viewAll);
        } else {
            notifHead.getChildren().addAll(notifTitle, nsp, viewAll);
        }
        notifPreview.getChildren().add(notifHead);

        List<Notification> recent = ns.getActive().stream().limit(3).toList();
        if (recent.isEmpty()) {
            Label empty = new Label("No notifications yet.");
            empty.getStyleClass().add("card-sub");
            notifPreview.getChildren().add(empty);
        } else {
            for (Notification n : recent) {
                HBox nrow = new HBox(12); nrow.setAlignment(Pos.CENTER_LEFT);
                nrow.setPadding(new Insets(10, 0, 10, 0));
                nrow.setStyle("-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;");
                Label bell = new Label("🔔");
                bell.setStyle("-fx-background-color:#FEF3C7;-fx-background-radius:8px;-fx-padding:6 8 6 8;-fx-font-size:14px;");
                VBox nc = new VBox(3); HBox.setHgrow(nc, Priority.ALWAYS);
                Label ntl = new Label(n.getTitle()); ntl.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
                Label nbl = new Label(n.getBody());  nbl.setStyle("-fx-font-size:12px;-fx-text-fill:#6B7280;-fx-wrap-text:true;"); nbl.setMaxWidth(500);
                nc.getChildren().addAll(ntl, nbl);
                String ts = n.getCreatedAt()!=null?
                        n.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM · HH:mm")):"";
                Label tl = new Label(ts); tl.setStyle("-fx-font-size:10px;-fx-text-fill:#9CA3AF;");
                nrow.getChildren().addAll(bell, nc, tl);
                notifPreview.getChildren().add(nrow);
            }
        }

        // Pending orders preview
        VBox pendCard = new VBox(12); pendCard.getStyleClass().add("card");
        Label pendTitle = new Label("Pending Orders — Action Required");
        pendTitle.getStyleClass().add("card-title");
        pendCard.getChildren().add(pendTitle);

        List<Order> pendOrders = os.getAllOrders().stream()
                .filter(o->"PENDING".equals(o.getStatus())).limit(5).toList();
        if (pendOrders.isEmpty()) {
            Label ok = new Label("✓ All orders processed — nothing pending!");
            ok.setStyle("-fx-text-fill:#059669;-fx-font-size:13px;-fx-font-weight:bold;");
            pendCard.getChildren().add(ok);
        } else {
            for (Order o : pendOrders) {
                HBox row = new HBox(12); row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(8,0,8,0));
                row.setStyle("-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;");
                Label idLbl = new Label("#"+o.getId());
                idLbl.setStyle("-fx-background-color:#EEF2FF;-fx-text-fill:#2563EB;-fx-font-weight:bold;" +
                        "-fx-background-radius:8px;-fx-padding:5 10 5 10;-fx-font-size:11px;");
                Label custL = new Label("Customer #"+o.getCustomerId());
                custL.setStyle("-fx-font-size:13px;-fx-text-fill:#1A1D2E;-fx-font-weight:bold;");
                Label prodL = new Label("Product #"+o.getProductId()+"  ×"+o.getQuantity());
                prodL.setStyle("-fx-font-size:12px;-fx-text-fill:#9CA3AF;");
                HBox rowSp = new HBox(); HBox.setHgrow(rowSp, Priority.ALWAYS);
                Label badge = new Label("PENDING"); badge.getStyleClass().add("badge-pending");
                row.getChildren().addAll(idLbl, custL, prodL, rowSp, badge);
                pendCard.getChildren().add(row);
            }
        }

        page.getChildren().addAll(topBar, statsRow, notifPreview, pendCard);
        return wrap(page);
    }

    // ── Notifications (read-only for staff) ───────────────────────────────────
    private static ScrollPane buildNotifications() {
        NotificationService ns = new NotificationService();
        ns.markAllRead(); // Mark all read when staff opens this page

        VBox page = new VBox(22); page.getStyleClass().add("content-area");

        HBox topBar = new HBox(); topBar.setAlignment(Pos.CENTER_LEFT);
        VBox tb = new VBox(2);
        Label pt = new Label("Notifications"); pt.getStyleClass().add("section-title");
        Label ps2 = new Label("Messages from the owner");
        ps2.getStyleClass().add("section-subtitle");
        tb.getChildren().addAll(pt, ps2);
        HBox sp = new HBox(); HBox.setHgrow(sp, Priority.ALWAYS);
        topBar.getChildren().addAll(tb, sp, userChip());

        VBox listCard = new VBox(14); listCard.getStyleClass().add("card");
        Label listTitle = new Label("All Notifications"); listTitle.getStyleClass().add("card-title");
        listCard.getChildren().add(listTitle);

        List<Notification> notifs = ns.getActive();
        if (notifs.isEmpty()) {
            Label empty = new Label("No notifications from the owner yet.");
            empty.getStyleClass().add("card-sub");
            listCard.getChildren().add(empty);
        } else {
            for (Notification n : notifs) {
                VBox notifBox = new VBox(6);
                notifBox.setStyle("-fx-background-color:#F9FAFB;-fx-background-radius:12px;-fx-padding:16;" +
                        "-fx-border-color:#E5E7EB;-fx-border-radius:12px;-fx-border-width:1px;");
                HBox nHead = new HBox(10); nHead.setAlignment(Pos.CENTER_LEFT);
                Label bell = new Label("🔔"); bell.setStyle("-fx-font-size:16px;");
                Label ntl = new Label(n.getTitle()); ntl.getStyleClass().add("notif-title");
                HBox nsp = new HBox(); HBox.setHgrow(nsp, Priority.ALWAYS);
                String ts = n.getCreatedAt()!=null?
                        n.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm")):"";
                Label tl = new Label(ts); tl.getStyleClass().add("notif-time");
                nHead.getChildren().addAll(bell, ntl, nsp, tl);
                Label bodyL = new Label(n.getBody()); bodyL.getStyleClass().add("notif-body");
                bodyL.setWrapText(true); bodyL.setMaxWidth(Double.MAX_VALUE);
                notifBox.getChildren().addAll(nHead, bodyL);
                listCard.getChildren().add(notifBox);
            }
        }

        page.getChildren().addAll(topBar, listCard);
        return wrap(page);
    }

    // ── Products (read-only) ──────────────────────────────────────────────────
    private static ScrollPane buildProducts() {
        ProductService ps = new ProductService();
        VBox page = new VBox(22); page.getStyleClass().add("content-area");

        HBox topBar = new HBox(); topBar.setAlignment(Pos.CENTER_LEFT);
        Label pt = new Label("Product Inventory"); pt.getStyleClass().add("section-title");
        HBox sp = new HBox(); HBox.setHgrow(sp, Priority.ALWAYS);
        topBar.getChildren().addAll(pt, sp, userChip());

        Label note = new Label("ℹ  View only — contact the owner to add, edit, or remove products.");
        note.setStyle("-fx-font-size:12px;-fx-text-fill:#6B7280;-fx-padding:10 14 10 14;" +
                "-fx-background-color:#EEF2FF;-fx-background-radius:10px;");

        TableView<Product> table = new TableView<>();
        table.getStyleClass().add("table-dark");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Product,Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d->new SimpleIntegerProperty(d.getValue().getId()).asObject()); idCol.setMaxWidth(60);
        TableColumn<Product,String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getName()));
        TableColumn<Product,Double> priceCol = new TableColumn<>("Price (₹)");
        priceCol.setCellValueFactory(d->new SimpleDoubleProperty(d.getValue().getPrice()).asObject()); priceCol.setMaxWidth(120);
        TableColumn<Product,Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(d->new SimpleIntegerProperty(d.getValue().getStock()).asObject()); stockCol.setMaxWidth(90);
        stockCol.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(Integer item,boolean empty){
                super.updateItem(item,empty);
                if(empty||item==null){setText(null);setStyle("");return;}
                setText(String.valueOf(item));
                setStyle(item<10?"-fx-text-fill:#DC2626;-fx-font-weight:bold;":"-fx-text-fill:#059669;-fx-font-weight:bold;");
            }});

        table.getColumns().addAll(idCol, nameCol, priceCol, stockCol);
        table.setItems(FXCollections.observableArrayList(ps.getAllProducts()));

        VBox tableCard = new VBox(14); tableCard.getStyleClass().add("card"); VBox.setVgrow(tableCard, Priority.ALWAYS);
        tableCard.getChildren().addAll(note, table);
        page.getChildren().addAll(topBar, tableCard);
        return wrap(page);
    }

    // ── Orders (can update status) ────────────────────────────────────────────
    private static ScrollPane buildOrders() {
        OrderService os = new OrderService();
        VBox page = new VBox(22); page.getStyleClass().add("content-area");

        HBox topBar = new HBox(); topBar.setAlignment(Pos.CENTER_LEFT);
        VBox tb = new VBox(2);
        Label pt = new Label("Manage Orders"); pt.getStyleClass().add("section-title");
        Label ps = new Label("Update order status as you process them"); ps.getStyleClass().add("section-subtitle");
        tb.getChildren().addAll(pt, ps);
        HBox sp = new HBox(); HBox.setHgrow(sp, Priority.ALWAYS);
        topBar.getChildren().addAll(tb, sp, userChip());

        // Status update form
        VBox formCard = new VBox(14); formCard.getStyleClass().add("card");
        Label formLbl = new Label("Update Order Status"); formLbl.getStyleClass().add("card-title");
        HBox formRow = new HBox(12); formRow.setAlignment(Pos.CENTER_LEFT);

        TableView<Order> table = buildOrderTable();
        table.setItems(FXCollections.observableArrayList(os.getAllOrders()));

        TextField idField = new TextField(); idField.setPromptText("Order ID");
        idField.getStyleClass().add("text-field-dark"); idField.setPrefWidth(110);
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getStyleClass().add("combo-dark");
        statusCombo.getItems().addAll("PENDING","PROCESSING","COMPLETED","CANCELLED");
        statusCombo.setPromptText("New status"); statusCombo.setPrefWidth(170);
        Button updateBtn = new Button("Update Status"); updateBtn.getStyleClass().add("btn-primary");
        Label errL = errLabel(); Label okL = okLabel();

        table.getSelectionModel().selectedItemProperty().addListener((obs,o,sel)->{
            if(sel!=null) idField.setText(String.valueOf(sel.getId()));
        });

        updateBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String status = statusCombo.getValue();
                if (status==null) throw new IllegalArgumentException("Select a status.");
                if (os.updateOrderStatus(id, status)) {
                    table.setItems(FXCollections.observableArrayList(os.getAllOrders()));
                    idField.clear(); statusCombo.setValue(null);
                    showLabel(okL,"Order #"+id+" updated to "+status);
                    errL.setVisible(false); errL.setManaged(false);
                }
            } catch (NumberFormatException ex) { showLabel(errL,"Order ID must be a number."); okL.setVisible(false);okL.setManaged(false);
            } catch (IllegalArgumentException ex) { showLabel(errL,ex.getMessage()); okL.setVisible(false);okL.setManaged(false);}
        });

        formRow.getChildren().addAll(idField, statusCombo, updateBtn);
        formCard.getChildren().addAll(formLbl, formRow, errL, okL);

        VBox tableCard = new VBox(14); tableCard.getStyleClass().add("card"); VBox.setVgrow(tableCard, Priority.ALWAYS);
        Label tl = new Label("All Orders  (click a row to auto-fill ID)"); tl.getStyleClass().add("card-title");
        tableCard.getChildren().addAll(tl, table);

        page.getChildren().addAll(topBar, formCard, tableCard);
        return wrap(page);
    }

    private static TableView<Order> buildOrderTable() {
        TableView<Order> t = new TableView<>(); t.getStyleClass().add("table-dark");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); t.setPrefHeight(380);

        TableColumn<Order,Integer> idCol  = new TableColumn<>("ID");
        idCol.setCellValueFactory(d->new SimpleIntegerProperty(d.getValue().getId()).asObject()); idCol.setMaxWidth(60);
        TableColumn<Order,Integer> cCol   = new TableColumn<>("Customer");
        cCol.setCellValueFactory(d->new SimpleIntegerProperty(d.getValue().getCustomerId()).asObject()); cCol.setMaxWidth(90);
        TableColumn<Order,Integer> pCol   = new TableColumn<>("Product");
        pCol.setCellValueFactory(d->new SimpleIntegerProperty(d.getValue().getProductId()).asObject()); pCol.setMaxWidth(90);
        TableColumn<Order,Integer> qCol   = new TableColumn<>("Qty");
        qCol.setCellValueFactory(d->new SimpleIntegerProperty(d.getValue().getQuantity()).asObject()); qCol.setMaxWidth(65);
        TableColumn<Order,String> sCol    = new TableColumn<>("Status");
        sCol.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getStatus()));
        sCol.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(String item,boolean empty){
                super.updateItem(item,empty);
                if(empty||item==null){setGraphic(null);return;}
                Label b=new Label(item); b.getStyleClass().add(bc(item)); setGraphic(b);
            }});
        TableColumn<Order,String> tCol    = new TableColumn<>("Placed At");
        tCol.setCellValueFactory(d->{var t2=d.getValue().getCreatedAt();
            return new SimpleStringProperty(t2!=null?t2.toString().replace("T"," ").substring(0,16):"—");});

        t.getColumns().addAll(idCol,cCol,pCol,qCol,sCol,tCol);
        return t;
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private static VBox statCard(String icon, String val, String lbl, String color, String boxStyle) {
        VBox card = new VBox(12); card.getStyleClass().add("card");
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size:20px;-fx-text-fill:"+color+";-fx-background-radius:12px;-fx-padding:10;");
        StackPane iconBox = new StackPane(iconLbl); iconBox.getStyleClass().add(boxStyle);
        Label labelLbl = new Label(lbl); labelLbl.getStyleClass().add("card-sub");
        Label valLbl = new Label(val);
        valLbl.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        HBox top = new HBox(10, iconBox, labelLbl); top.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().addAll(top, valLbl); return card;
    }

    private static HBox userChip() {
        HBox chip = new HBox(8); chip.getStyleClass().add("user-chip"); chip.setAlignment(Pos.CENTER);
        Label un = new Label(Session.getCurrentUser().getUsername()); un.getStyleClass().add("user-chip-name");
        Label ur = new Label("Staff"); ur.setStyle("-fx-font-size:11px;-fx-text-fill:#2563EB;-fx-font-weight:bold;");
        chip.getChildren().addAll(un, ur); return chip;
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

    private static ScrollPane wrap(VBox page) {
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F4F6FA;");
        return scroll;
    }

    private static String bc(String s) {
        return switch(s){case "COMPLETED"->"badge-completed";case "CANCELLED"->"badge-cancelled";
            case "PROCESSING"->"badge-processing";default->"badge-pending";};
    }
}