package com.bms.ui.controllers;

import com.bms.model.Order;
import com.bms.model.Payment;
import com.bms.model.Product;
import com.bms.service.OrderService;
import com.bms.service.PaymentService;
import com.bms.service.ProductService;
import com.bms.ui.Session;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OrdersPageController {

    // ── Owner view ────────────────────────────────────────────────────────────
    public static VBox buildOwner() {
        OrderService os   = new OrderService();
        PaymentService ps = new PaymentService();

        VBox page = new VBox(22); page.getStyleClass().add("content-area");

        HBox topBar = new HBox(); topBar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Orders"); title.getStyleClass().add("section-title");
        topBar.getChildren().add(title);

        // Payment stats
        double revenue   = ps.getTotalRevenue();
        int paidCount    = ps.getPaidCount();
        int totalOrders  = os.getTotalOrdersCount();
        int unpaid       = totalOrders - paidCount;

        HBox statsRow = new HBox(14);
        statsRow.getChildren().addAll(
                statCard("◈", "Total Revenue", String.format("₹%.2f", revenue), "#22C55E"),
                statCard("◉", "Paid Orders",   String.valueOf(paidCount),        "#8B5CF6"),
                statCard("◆", "Unpaid Orders", String.valueOf(unpaid),           "#F59E0B")
        );
        for (javafx.scene.Node n : statsRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Status update form
        VBox formCard = new VBox(14); formCard.getStyleClass().add("card");
        Label formTitle = new Label("Update Order Status"); formTitle.getStyleClass().add("card-title");
        HBox formRow = new HBox(12); formRow.setAlignment(Pos.CENTER_LEFT);

        TableView<Order> table = ownerTable(ps);
        table.setItems(FXCollections.observableArrayList(os.getAllOrders()));

        TextField idField = new TextField(); idField.setPromptText("Order ID");
        idField.getStyleClass().add("text-field-dark"); idField.setPrefWidth(110);
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getStyleClass().add("combo-dark");
        statusCombo.getItems().addAll("PENDING","PROCESSING","COMPLETED","CANCELLED");
        statusCombo.setPromptText("New status"); statusCombo.setPrefWidth(170);
        Button updateBtn = new Button("Update"); updateBtn.getStyleClass().add("btn-primary");
        Label errL = errLabel();

        table.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) idField.setText(String.valueOf(sel.getId()));
        });

        updateBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String status = statusCombo.getValue();
                if (status == null) throw new IllegalArgumentException("Select a status.");
                if (os.updateOrderStatus(id, status)) {
                    table.setItems(FXCollections.observableArrayList(os.getAllOrders()));
                    idField.clear(); statusCombo.setValue(null);
                    errL.setVisible(false); errL.setManaged(false);
                }
            } catch (NumberFormatException ex) { showErr(errL,"Order ID must be a number.");
            } catch (IllegalArgumentException ex) { showErr(errL, ex.getMessage()); }
        });

        formRow.getChildren().addAll(idField, statusCombo, updateBtn);
        formCard.getChildren().addAll(formTitle, formRow, errL);

        VBox tableCard = new VBox(14); tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        Label tl = new Label("All Orders (click row to fill ID)"); tl.getStyleClass().add("card-title");
        tableCard.getChildren().addAll(tl, table);

        page.getChildren().addAll(topBar, statsRow, formCard, tableCard);
        return scrollWrap(page);
    }

    // ── Customer view ─────────────────────────────────────────────────────────
    public static VBox buildCustomer() {
        OrderService os    = new OrderService();
        ProductService prs = new ProductService();
        PaymentService ps  = new PaymentService();
        int custId = Session.getCurrentUser().getId();

        VBox page = new VBox(22); page.getStyleClass().add("content-area");
        Label title = new Label("My Orders & Payments"); title.getStyleClass().add("section-title");

        // Place order form
        VBox formCard = new VBox(14); formCard.getStyleClass().add("card");
        Label formTitle = new Label("Place New Order"); formTitle.getStyleClass().add("card-title");
        HBox formRow = new HBox(12); formRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<Product> productCombo = new ComboBox<>();
        productCombo.getStyleClass().add("combo-dark");
        productCombo.getItems().addAll(prs.getAllProducts());
        productCombo.setPromptText("Select product");
        productCombo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty||p==null?null:p.getName()+" — ₹"+p.getPrice()+" (Stock:"+p.getStock()+")");
            }});
        productCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty||p==null?null:p.getName()+" — ₹"+p.getPrice());
            }});
        HBox.setHgrow(productCombo, Priority.ALWAYS);

        TextField qtyField = new TextField(); qtyField.setPromptText("Qty");
        qtyField.getStyleClass().add("text-field-dark"); qtyField.setPrefWidth(100);

        Button placeBtn = new Button("Place Order"); placeBtn.getStyleClass().add("btn-primary");
        Label orderErr = errLabel();
        Label orderOk  = okLabel();

        // Observable lists for instant refresh
        ObservableList<Order>   orderObs = FXCollections.observableArrayList(os.getOrdersByCustomer(custId));
        ObservableList<Payment> payObs   = FXCollections.observableArrayList(ps.getPaymentsByCustomer(custId));

        TableView<Order>   orderTable = customerOrderTable(os, ps, custId, orderObs, payObs);
        TableView<Payment> payTable   = payTable();
        orderTable.setItems(orderObs);
        payTable.setItems(payObs);

        placeBtn.setOnAction(e -> {
            try {
                Product sel = productCombo.getValue();
                if (sel == null) throw new IllegalArgumentException("Select a product.");
                int qty = Integer.parseInt(qtyField.getText().trim());
                if (os.placeOrder(custId, sel.getId(), qty)) {
                    showOk(orderOk, "Order placed!");
                    orderErr.setVisible(false); orderErr.setManaged(false);
                    qtyField.clear(); productCombo.setValue(null);
                    productCombo.getItems().setAll(prs.getAllProducts());
                    orderObs.setAll(os.getOrdersByCustomer(custId));
                    payObs.setAll(ps.getPaymentsByCustomer(custId));
                }
            } catch (NumberFormatException ex) { showErr(orderErr,"Quantity must be a number."); orderOk.setVisible(false); orderOk.setManaged(false);
            } catch (IllegalArgumentException ex) { showErr(orderErr, ex.getMessage()); orderOk.setVisible(false); orderOk.setManaged(false); }
        });

        formRow.getChildren().addAll(productCombo, qtyField, placeBtn);
        formCard.getChildren().addAll(formTitle, formRow, orderErr, orderOk);

        VBox tableCard = new VBox(14); tableCard.getStyleClass().add("card"); VBox.setVgrow(tableCard, Priority.ALWAYS);
        Label tl = new Label("My Orders  (click Pay to pay, ⬇ for receipt)"); tl.getStyleClass().add("card-title");
        tableCard.getChildren().addAll(tl, orderTable);

        VBox payCard = new VBox(14); payCard.getStyleClass().add("card");
        Label pl = new Label("Payment History"); pl.getStyleClass().add("card-title");
        payCard.getChildren().addAll(pl, payTable);

        page.getChildren().addAll(title, formCard, tableCard, payCard);
        return scrollWrap(page);
    }

    // ── Tables ────────────────────────────────────────────────────────────────
    private static TableView<Order> ownerTable(PaymentService ps) {
        TableView<Order> t = new TableView<>(); t.getStyleClass().add("table-dark");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); t.setPrefHeight(340);

        t.getColumns().addAll(
                intCol("ID",  o -> o.getId()),
                intCol("Cust",o -> o.getCustomerId()),
                intCol("Prod",o -> o.getProductId()),
                intCol("Qty", o -> o.getQuantity()),
                badgeCol("Status", o -> o.getStatus()),
                badgeCol2("Payment", o -> ps.isOrderPaid(o.getId()) ? "PAID" : "UNPAID"),
                strCol("Placed At", o -> {
                    var t2 = o.getCreatedAt();
                    return t2!=null ? t2.toString().replace("T"," ").substring(0,16) : "—";
                })
        );
        return t;
    }

    private static TableView<Order> customerOrderTable(
            OrderService os, PaymentService ps, int custId,
            ObservableList<Order> orderObs, ObservableList<Payment> payObs) {

        TableView<Order> t = new TableView<>(); t.getStyleClass().add("table-dark");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); t.setPrefHeight(280);

        TableColumn<Order,Void> actionCol = new TableColumn<>("Actions");
        actionCol.setMinWidth(220);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button payBtn = new Button("Pay");
            final Button dlBtn  = new Button("⬇ Receipt");
            final HBox box = new HBox(8, payBtn, dlBtn);
            { box.setAlignment(Pos.CENTER_LEFT); }

            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Order order = getTableView().getItems().get(getIndex());
                boolean paid = ps.isOrderPaid(order.getId());

                payBtn.setStyle(paid
                        ? "-fx-background-color:#1A1A1A;-fx-text-fill:#444;-fx-font-size:11px;-fx-background-radius:6px;-fx-padding:4 12 4 12;"
                        : "-fx-background-color:#22C55E;-fx-text-fill:#000;-fx-font-weight:bold;-fx-font-size:11px;-fx-background-radius:6px;-fx-padding:4 12 4 12;-fx-cursor:hand;");
                dlBtn.setStyle("-fx-background-color:#222;-fx-text-fill:#FFF;-fx-font-size:11px;-fx-background-radius:6px;-fx-padding:4 12 4 12;-fx-cursor:hand;");
                payBtn.setDisable(paid);

                payBtn.setOnAction(e -> {
                    if (ps.isOrderPaid(order.getId())) { alert("Paid","Already paid."); return; }
                    // Calculate exact amount
                    List<Product> products = new ProductService().getAllProducts();
                    Product prod = products.stream().filter(p->p.getId()==order.getProductId()).findFirst().orElse(null);
                    double exactAmount = prod != null ? prod.getPrice() * order.getQuantity() : 0;
                    showPayDialog(order, ps, custId, exactAmount, () -> {
                        orderObs.setAll(os.getOrdersByCustomer(custId));
                        payObs.setAll(ps.getPaymentsByCustomer(custId));
                        getTableView().refresh();
                    });
                });

                dlBtn.setOnAction(e -> {
                    Payment p = ps.getPaymentByOrder(order.getId());
                    if (p == null) { alert("Not Paid","Pay first."); return; }
                    showReceiptDialog(order, p);
                });

                setGraphic(box);
            }
        });

        t.getColumns().addAll(
                intCol("ID",  o -> o.getId()),
                intCol("Prod",o -> o.getProductId()),
                intCol("Qty", o -> o.getQuantity()),
                badgeCol("Status", o -> o.getStatus()),
                strCol("Placed At", o -> {
                    var t2 = o.getCreatedAt();
                    return t2!=null ? t2.toString().replace("T"," ").substring(0,16) : "—";
                }),
                actionCol
        );
        return t;
    }

    private static TableView<Payment> payTable() {
        TableView<Payment> t = new TableView<>(); t.getStyleClass().add("table-dark");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); t.setPrefHeight(200);

        TableColumn<Payment,Integer> idCol  = new TableColumn<>("Pmt #");
        idCol.setCellValueFactory(d->new SimpleIntegerProperty(d.getValue().getId()).asObject()); idCol.setMaxWidth(70);
        TableColumn<Payment,Integer> ordCol = new TableColumn<>("Order");
        ordCol.setCellValueFactory(d->new SimpleIntegerProperty(d.getValue().getOrderId()).asObject()); ordCol.setMaxWidth(70);
        TableColumn<Payment,Double> amtCol  = new TableColumn<>("Amount (₹)");
        amtCol.setCellValueFactory(d->new SimpleDoubleProperty(d.getValue().getAmount()).asObject());
        TableColumn<Payment,String> mCol    = new TableColumn<>("Method");
        mCol.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getMethod())); mCol.setMaxWidth(110);

        TableColumn<Payment,String> sCol = new TableColumn<>("Status");
        sCol.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getStatus())); sCol.setMaxWidth(90);
        sCol.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(String item,boolean empty){
                super.updateItem(item,empty);
                if(empty||item==null){setGraphic(null);return;}
                Label b=new Label(item); b.getStyleClass().add("PAID".equals(item)?"badge-completed":"badge-pending");
                setGraphic(b);
            }});

        TableColumn<Payment,String> tCol = new TableColumn<>("Paid At");
        tCol.setCellValueFactory(d->{var tt=d.getValue().getPaidAt();
            return new SimpleStringProperty(tt!=null?tt.toString().replace("T"," ").substring(0,16):"—");});

        t.getColumns().addAll(idCol, ordCol, amtCol, mCol, sCol, tCol);
        return t;
    }

    // ── Pay Dialog ────────────────────────────────────────────────────────────
    private static void showPayDialog(Order order, PaymentService ps, int custId,
                                      double exactAmount, Runnable onSuccess) {
        Stage d = new Stage(); d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Pay for Order #" + order.getId()); d.setResizable(false);

        VBox root = new VBox(16);
        root.setStyle("-fx-background-color:#181818;-fx-padding:28;"); root.setPrefWidth(360);

        Label title = new Label("Complete Payment");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#FFFFFF;");

        // Order summary
        VBox summary = new VBox(8);
        summary.setStyle("-fx-background-color:#222;-fx-background-radius:10px;-fx-padding:14;");
        summary.getChildren().addAll(
                infoRow("Order ID:",   "#"+order.getId()),
                infoRow("Product:",    "ID "+order.getProductId()),
                infoRow("Qty:",        String.valueOf(order.getQuantity())),
                infoRow("Total Due:","₹"+String.format("%.2f", exactAmount))
        );

        // Amount — pre-filled, read-only
        Label amtLbl = new Label("AMOUNT PAYABLE (₹)"); amtLbl.getStyleClass().add("login-label");
        TextField amtField = new TextField(String.format("%.2f", exactAmount));
        amtField.setEditable(false);
        amtField.setStyle("-fx-background-color:#1A1A1A;-fx-text-fill:#22C55E;-fx-font-weight:bold;" +
                "-fx-font-size:16px;-fx-background-radius:8px;-fx-border-color:#333;-fx-border-radius:8px;" +
                "-fx-border-width:1px;-fx-padding:10 14 10 14;");

        Label methodLbl = new Label("PAYMENT METHOD"); methodLbl.getStyleClass().add("login-label");
        ComboBox<String> method = new ComboBox<>();
        method.getStyleClass().add("combo-dark");
        method.getItems().addAll("CARD","UPI","CASH","NET BANKING");
        method.setPromptText("Select method"); method.setMaxWidth(Double.MAX_VALUE);

        Label errL = errLabel();

        Button confirmBtn = new Button("Confirm Payment — ₹"+String.format("%.2f",exactAmount));
        confirmBtn.setMaxWidth(Double.MAX_VALUE); confirmBtn.setPrefHeight(44);
        confirmBtn.setStyle("-fx-background-color:#22C55E;-fx-text-fill:#000;-fx-font-weight:bold;" +
                "-fx-font-size:14px;-fx-background-radius:10px;-fx-cursor:hand;");

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:#555;-fx-font-size:12px;-fx-cursor:hand;");
        cancelBtn.setOnAction(e -> d.close());

        confirmBtn.setOnAction(e -> {
            String m = method.getValue();
            if (m == null) { showErr(errL, "Select a payment method."); return; }
            try {
                boolean ok = ps.makePayment(order.getId(), custId, exactAmount, m);
                if (ok) {
                    d.close();
                    onSuccess.run();
                    alert("Payment Successful",
                            "Payment of ₹"+String.format("%.2f",exactAmount)+" via "+m+
                                    " confirmed!\nYou can now download your receipt.");
                }
            } catch (IllegalArgumentException ex) { showErr(errL, ex.getMessage()); }
        });

        root.getChildren().addAll(title, summary,
                new VBox(7, amtLbl, amtField),
                new VBox(7, methodLbl, method),
                errL, confirmBtn, cancelBtn);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(OrdersPageController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        d.setScene(scene);
        d.showAndWait();
    }

    // ── Receipt Dialog ────────────────────────────────────────────────────────
    private static void showReceiptDialog(Order order, Payment payment) {
        Stage d = new Stage(); d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Receipt — Order #"+order.getId()); d.setResizable(false);

        VBox root = new VBox(14);
        root.setStyle("-fx-background-color:#181818;-fx-padding:26;"); root.setPrefWidth(340);

        Label title = new Label("Payment Receipt");
        title.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:#FFFFFF;");
        Label sub = new Label("Order #"+order.getId()+"  •  ₹"+
                String.format("%.2f",payment.getAmount())+"  •  "+payment.getMethod());
        sub.setStyle("-fx-text-fill:#888;-fx-font-size:12px;");

        Label feedback = new Label();
        feedback.setStyle("-fx-font-size:12px;-fx-text-fill:#22C55E;-fx-wrap-text:true;");
        feedback.setVisible(false); feedback.setManaged(false);

        Button csvBtn = btn("⬇  Download CSV", "#1E2E1E", "#22C55E");
        Button txtBtn = btn("⬇  Download Text Receipt", "#1E1530", "#8B5CF6");
        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:#555;-fx-cursor:hand;-fx-font-size:12px;");
        closeBtn.setOnAction(e -> d.close());

        csvBtn.setOnAction(e -> { String p = saveCSV(order,payment); showFb(feedback,"✓ Saved: "+p); });
        txtBtn.setOnAction(e -> { String p = saveTXT(order,payment); showFb(feedback,"✓ Saved: "+p); });

        root.getChildren().addAll(title, sub, csvBtn, txtBtn, feedback, closeBtn);
        Scene scene = new Scene(root);
        scene.getStylesheets().add(OrdersPageController.class
                .getResource("/css/dark-theme.css").toExternalForm());
        d.setScene(scene);
        d.showAndWait();
    }

    // ── File downloads ────────────────────────────────────────────────────────
    private static String saveCSV(Order o, Payment p) {
        String path = System.getProperty("user.home") + File.separator + "receipt_order_"+o.getId()+".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("MY BUSINESS - PAYMENT RECEIPT");
            pw.println("Field,Value");
            pw.println("Receipt No,"+p.getId());
            pw.println("Order ID,"+o.getId());
            pw.println("Customer ID,"+o.getCustomerId());
            pw.println("Product ID,"+o.getProductId());
            pw.println("Quantity,"+o.getQuantity());
            pw.println("Order Status,"+o.getStatus());
            pw.println("Amount Paid (INR),"+String.format("%.2f",p.getAmount()));
            pw.println("Payment Method,"+p.getMethod());
            pw.println("Payment Status,"+p.getStatus());
            pw.println("Paid At,"+(p.getPaidAt()!=null?
                    p.getPaidAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")):"—"));
            pw.println("Generated At,"+
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")));
        } catch (IOException ex) { ex.printStackTrace(); }
        return path;
    }

    private static String saveTXT(Order o, Payment p) {
        // Save as .txt — avoids OS trying to render PDF and failing
        String path = System.getProperty("user.home") + File.separator + "receipt_order_"+o.getId()+".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            String line = "=".repeat(50);
            pw.println(line);
            pw.println("        MY BUSINESS — PAYMENT RECEIPT");
            pw.println(line);
            pw.println();
            pw.printf("  Receipt No    : %d%n", p.getId());
            pw.printf("  Order ID      : %d%n", o.getId());
            pw.printf("  Customer ID   : %d%n", o.getCustomerId());
            pw.printf("  Product ID    : %d%n", o.getProductId());
            pw.printf("  Quantity      : %d%n", o.getQuantity());
            pw.printf("  Order Status  : %s%n", o.getStatus());
            pw.println();
            pw.println("-".repeat(50));
            pw.printf("  Amount Paid   : INR %.2f%n", p.getAmount());
            pw.printf("  Method        : %s%n", p.getMethod());
            pw.printf("  Status        : %s%n", p.getStatus());
            pw.printf("  Paid At       : %s%n", p.getPaidAt()!=null?
                    p.getPaidAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")):"—");
            pw.println("-".repeat(50));
            pw.println();
            pw.printf("  Generated     : %s%n",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")));
            pw.println();
            pw.println(line);
            pw.println("       Thank you for your payment!");
            pw.println(line);
        } catch (IOException ex) { ex.printStackTrace(); }
        return path;
    }

    // ── Column factory helpers ────────────────────────────────────────────────
    @FunctionalInterface interface OFn<T> { T apply(Order o); }

    private static TableColumn<Order,Integer> intCol(String name, OFn<Integer> fn) {
        TableColumn<Order,Integer> col = new TableColumn<>(name);
        col.setCellValueFactory(d->new SimpleIntegerProperty(fn.apply(d.getValue())).asObject());
        col.setMaxWidth(80); return col;
    }
    private static TableColumn<Order,String> strCol(String name, OFn<String> fn) {
        TableColumn<Order,String> col = new TableColumn<>(name);
        col.setCellValueFactory(d->new SimpleStringProperty(fn.apply(d.getValue())));
        return col;
    }
    private static TableColumn<Order,String> badgeCol(String name, OFn<String> fn) {
        TableColumn<Order,String> col = strCol(name, fn);
        col.setCellFactory(c->new TableCell<>(){
            @Override protected void updateItem(String item,boolean empty){
                super.updateItem(item,empty);
                if(empty||item==null){setGraphic(null);return;}
                Label b=new Label(item);
                b.getStyleClass().add(switch(item){
                    case "COMPLETED"->"badge-completed";
                    case "CANCELLED"->"badge-cancelled";
                    case "PROCESSING"->"badge-processing";
                    default->"badge-pending";
                }); setGraphic(b);
            }});
        return col;
    }
    private static TableColumn<Order,String> badgeCol2(String name, OFn<String> fn) {
        TableColumn<Order,String> col = strCol(name, fn);
        col.setCellFactory(c->new TableCell<>(){
            @Override protected void updateItem(String item,boolean empty){
                super.updateItem(item,empty);
                if(empty||item==null){setGraphic(null);return;}
                Label b=new Label(item);
                b.getStyleClass().add("PAID".equals(item)?"badge-completed":"badge-pending");
                setGraphic(b);
            }});
        return col;
    }

    // ── Misc helpers ──────────────────────────────────────────────────────────
    private static HBox infoRow(String l, String v) {
        HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
        Label ll = new Label(l); ll.setStyle("-fx-text-fill:#888;-fx-font-size:12px;-fx-pref-width:90;");
        Label vl = new Label(v); vl.setStyle("-fx-text-fill:#FFF;-fx-font-size:12px;-fx-font-weight:bold;");
        row.getChildren().addAll(ll,vl); return row;
    }
    private static VBox statCard(String icon, String lbl, String val, String color) {
        VBox card = new VBox(8); card.getStyleClass().add("card");
        Label il = new Label(icon+"  "+lbl); il.getStyleClass().add("card-sub");
        Label vl = new Label(val); vl.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:"+color+";");
        card.getChildren().addAll(il,vl); return card;
    }
    private static Label errLabel() {
        Label l = new Label();
        l.setStyle("-fx-font-size:12px;-fx-text-fill:#EF4444;-fx-padding:6 10 6 10;" +
                "-fx-background-color:#2E0A0A;-fx-background-radius:6px;");
        l.setVisible(false); l.setManaged(false); l.setWrapText(true); l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }
    private static Label okLabel() {
        Label l = new Label(); l.setStyle("-fx-font-size:12px;-fx-text-fill:#22C55E;");
        l.setVisible(false); l.setManaged(false); return l;
    }
    private static void showErr(Label l, String msg) { l.setText(msg); l.setVisible(true); l.setManaged(true); }
    private static void showOk(Label l, String msg)  { l.setText(msg); l.setVisible(true); l.setManaged(true); }
    private static void showFb(Label l, String msg)  { l.setText(msg); l.setVisible(true); l.setManaged(true); }
    private static void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null); a.setTitle(title); a.showAndWait();
    }
    private static Button btn(String text, String bg, String fg) {
        Button b = new Button(text); b.setMaxWidth(Double.MAX_VALUE); b.setPrefHeight(40);
        b.setStyle("-fx-background-color:"+bg+";-fx-text-fill:"+fg+";-fx-font-weight:bold;" +
                "-fx-background-radius:10px;-fx-cursor:hand;-fx-font-size:13px;");
        return b;
    }
    private static VBox scrollWrap(VBox page) {
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        VBox wrapper = new VBox(); wrapper.getChildren().add(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }
}