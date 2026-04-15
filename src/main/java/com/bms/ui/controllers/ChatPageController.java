package com.bms.ui.controllers;

import com.bms.model.ChatMessage;
import com.bms.model.User;
import com.bms.service.ChatService;
import com.bms.service.UserService;
import com.bms.ui.Session;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Chat page — used by both Owner and Customer.
 * Owner sees a list of customers on the left and chats with selected one.
 * Customer sees a single chat window with the owner.
 */
public class ChatPageController {

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM · HH:mm");

    // ── Owner chat page ───────────────────────────────────────────────────────
    public static ScrollPane buildOwner() {
        ChatService chatService = new ChatService();
        UserService userService = new UserService();

        // Get all customers from DB
        List<User> customers = userService.getCustomers();

        // Root: sidebar list + chat panel
        HBox chatRoot = new HBox();
        chatRoot.setStyle("-fx-background-color:#F4F6FA;");
        chatRoot.setPrefHeight(700);

        // ── Left: customer list ──
        VBox leftPanel = new VBox(0);
        leftPanel.setStyle("-fx-background-color:#FFFFFF;-fx-border-color:#E5E7EB;" +
                "-fx-border-width:0 1 0 0;");
        leftPanel.setPrefWidth(260);
        leftPanel.setMinWidth(260);
        leftPanel.setMaxWidth(260);

        Label panelTitle = new Label("Conversations");
        panelTitle.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;" +
                "-fx-padding:18 16 12 16;-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;");
        panelTitle.setMaxWidth(Double.MAX_VALUE);
        leftPanel.getChildren().add(panelTitle);

        // Scrollable customer list
        ScrollPane custScroll = new ScrollPane();
        custScroll.setFitToWidth(true);
        custScroll.setStyle("-fx-background-color:transparent;-fx-background:transparent;-fx-border-color:transparent;");
        VBox custList = new VBox(0);
        custScroll.setContent(custList);
        VBox.setVgrow(custScroll, Priority.ALWAYS);
        leftPanel.getChildren().add(custScroll);

        // ── Right: chat area ──
        VBox rightPanel = new VBox();
        rightPanel.setStyle("-fx-background-color:#F4F6FA;");
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        // Empty state
        VBox emptyState = new VBox(12);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.setStyle("-fx-background-color:#F4F6FA;");
        VBox.setVgrow(emptyState, Priority.ALWAYS);
        Label emptyIcon = new Label("💬");
        emptyIcon.setStyle("-fx-font-size:48px;");
        Label emptyTitle = new Label("Select a customer to chat");
        emptyTitle.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#9CA3AF;");
        Label emptySub = new Label("Choose from the list on the left");
        emptySub.setStyle("-fx-font-size:13px;-fx-text-fill:#D1D5DB;");
        emptyState.getChildren().addAll(emptyIcon, emptyTitle, emptySub);
        rightPanel.getChildren().add(emptyState);

        chatRoot.getChildren().addAll(leftPanel, rightPanel);

        // State for polling
        final Timeline[] activePoller = {null};
        final int[] selectedCustomerId = {-1};

        // Populate customer list
        Runnable populateCusts = () -> {
            custList.getChildren().clear();

            if (customers.isEmpty()) {
                Label none = new Label("No customers yet");
                none.setStyle("-fx-text-fill:#9CA3AF;-fx-font-size:12px;-fx-padding:16;");
                custList.getChildren().add(none);
                return;
            }

            // Get all customers who have started a conversation
            List<Integer> existingConvos = chatService.getCustomerConversations(
                    Session.getCurrentUser().getId());

            // Show customers who've chatted, then rest
            for (User cust : customers) {
                boolean hasMsgs = existingConvos.contains(cust.getId());
                int unread = chatService.getUnreadFromCustomer(
                        cust.getId(), Session.getCurrentUser().getId());

                HBox custRow = new HBox(10);
                custRow.setAlignment(Pos.CENTER_LEFT);
                custRow.setPadding(new Insets(12, 14, 12, 14));
                custRow.setStyle("-fx-cursor:hand;-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;"
                        + (selectedCustomerId[0] == cust.getId()
                        ? "-fx-background-color:#EEF2FF;"
                        : "-fx-background-color:transparent;"));

                // Avatar
                StackPane avatar = new StackPane();
                javafx.scene.shape.Circle bg = new javafx.scene.shape.Circle(18);
                bg.setStyle("-fx-fill:" + (hasMsgs ? "#EEF2FF" : "#F3F4F6") + ";");
                Label initial = new Label(cust.getUsername().substring(0,1).toUpperCase());
                initial.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" +
                        (hasMsgs ? "#2563EB" : "#9CA3AF") + ";");
                avatar.getChildren().addAll(bg, initial);

                VBox info = new VBox(3); HBox.setHgrow(info, Priority.ALWAYS);
                Label nameL = new Label(cust.getUsername());
                nameL.setStyle("-fx-font-size:13px;-fx-font-weight:" +
                        (unread > 0 ? "bold" : "normal") + ";-fx-text-fill:#1A1D2E;");
                Label subL = new Label(hasMsgs ? "Tap to continue" : "Start conversation");
                subL.setStyle("-fx-font-size:11px;-fx-text-fill:#9CA3AF;");
                info.getChildren().addAll(nameL, subL);

                if (unread > 0) {
                    Label badge = new Label(String.valueOf(unread));
                    badge.setStyle("-fx-background-color:#2563EB;-fx-text-fill:#FFFFFF;-fx-font-size:10px;" +
                            "-fx-font-weight:bold;-fx-background-radius:20px;-fx-padding:2 7 2 7;");
                    custRow.getChildren().addAll(avatar, info, badge);
                } else {
                    custRow.getChildren().addAll(avatar, info);
                }

                custRow.setOnMouseEntered(e -> {
                    if (selectedCustomerId[0] != cust.getId())
                        custRow.setStyle("-fx-cursor:hand;-fx-background-color:#F9FAFB;" +
                                "-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;");
                });
                custRow.setOnMouseExited(e -> {
                    if (selectedCustomerId[0] != cust.getId())
                        custRow.setStyle("-fx-cursor:hand;-fx-background-color:transparent;" +
                                "-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;");
                });

                custRow.setOnMouseClicked(e -> {
                    selectedCustomerId[0] = cust.getId();
                    // Stop old poller
                    if (activePoller[0] != null) activePoller[0].stop();
                    // Build chat panel
                    rightPanel.getChildren().setAll(buildChatPanel(
                            cust, chatService, userService, activePoller, selectedCustomerId));
                    // Refresh customer list to update unread badges
                    javafx.application.Platform.runLater(() -> {
                        // Re-highlight selected
                        custList.getChildren().forEach(node -> {
                            if (node instanceof HBox h) {
                                boolean sel = h.getUserData() != null &&
                                        h.getUserData().equals(cust.getId());
                                h.setStyle("-fx-cursor:hand;-fx-background-color:" +
                                        (sel ? "#EEF2FF" : "transparent") +
                                        ";-fx-border-color:transparent transparent #F3F4F6 transparent;-fx-border-width:1px;");
                            }
                        });
                    });
                });

                custRow.setUserData(cust.getId());
                custList.getChildren().add(custRow);
            }
        };

        populateCusts.run();

        // Refresh customer list every 5s to update unread badges
        Timeline listRefresher = new Timeline(new KeyFrame(Duration.seconds(5), e -> populateCusts.run()));
        listRefresher.setCycleCount(Timeline.INDEFINITE);
        listRefresher.play();

        // Wrap everything
        VBox page = new VBox();
        page.setStyle("-fx-background-color:#F4F6FA;");

        HBox topBar = new HBox(14);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(20, 24, 14, 24));
        topBar.setStyle("-fx-background-color:#F4F6FA;");
        VBox tb = new VBox(2);
        Label pt = new Label("Customer Chat"); pt.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        Label ps = new Label("Reply to customer inquiries in real time");
        ps.setStyle("-fx-font-size:13px;-fx-text-fill:#9CA3AF;");
        tb.getChildren().addAll(pt, ps);
        topBar.getChildren().add(tb);

        VBox.setVgrow(chatRoot, Priority.ALWAYS);
        page.getChildren().addAll(topBar, chatRoot);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F4F6FA;-fx-border-color:transparent;");
        return scroll;
    }

    // ── Customer chat page ────────────────────────────────────────────────────
    public static ScrollPane buildCustomer() {
        ChatService chatService = new ChatService();
        UserService userService = new UserService();

        // Find owner
        User owner = userService.getAllUsers().stream()
                .filter(u -> "OWNER".equals(u.getRole()))
                .findFirst().orElse(null);

        VBox page = new VBox();
        page.setStyle("-fx-background-color:#F4F6FA;");

        HBox topBar = new HBox(14);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(20, 24, 14, 24));
        topBar.setStyle("-fx-background-color:#F4F6FA;");
        VBox tb = new VBox(2);
        Label pt = new Label("Chat with Owner"); pt.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        Label ps = new Label("Ask questions, get support — the owner will reply");
        ps.setStyle("-fx-font-size:13px;-fx-text-fill:#9CA3AF;");
        tb.getChildren().addAll(pt, ps);
        topBar.getChildren().add(tb);

        if (owner == null) {
            Label noOwner = new Label("Owner account not found. Please contact support.");
            noOwner.setStyle("-fx-text-fill:#DC2626;-fx-padding:20;");
            page.getChildren().addAll(topBar, noOwner);
        } else {
            final Timeline[] poller = {null};
            final int[] dummy = {owner.getId()};
            VBox chatPanel = buildChatPanel(owner, chatService, userService, poller, dummy);
            chatPanel.setPadding(new Insets(0, 24, 24, 24));
            VBox.setVgrow(chatPanel, Priority.ALWAYS);
            page.getChildren().addAll(topBar, chatPanel);
        }

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F4F6FA;-fx-border-color:transparent;");
        return scroll;
    }

    // ── Shared chat panel (used by both) ──────────────────────────────────────
    private static VBox buildChatPanel(User otherUser, ChatService chatService,
                                       UserService userService,
                                       Timeline[] pollerRef, int[] selectedId) {
        User me = Session.getCurrentUser();
        boolean iAmOwner = "OWNER".equals(me.getRole());

        // Who is sending to whom
        int myId       = me.getId();
        int otherId    = otherUser.getId();
        int ownerId    = iAmOwner ? myId : otherId;
        int customerId = iAmOwner ? otherId : myId;

        VBox panel = new VBox(0);
        panel.setStyle("-fx-background-color:#F4F6FA;");
        VBox.setVgrow(panel, Priority.ALWAYS);

        // ── Chat header ──
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 18, 14, 18));
        header.setStyle("-fx-background-color:#FFFFFF;-fx-border-color:#E5E7EB;" +
                "-fx-border-width:0 0 1 0;");

        StackPane avatar = new StackPane();
        javafx.scene.shape.Circle avatarBg = new javafx.scene.shape.Circle(18);
        avatarBg.setStyle("-fx-fill:#EEF2FF;");
        Label avatarL = new Label(otherUser.getUsername().substring(0,1).toUpperCase());
        avatarL.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:#2563EB;");
        avatar.getChildren().addAll(avatarBg, avatarL);

        VBox headerInfo = new VBox(2);
        Label headerName = new Label(otherUser.getUsername());
        headerName.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:#1A1D2E;");
        Label headerRole = new Label(otherUser.getRole().charAt(0) +
                otherUser.getRole().substring(1).toLowerCase());
        headerRole.setStyle("-fx-font-size:11px;-fx-text-fill:#9CA3AF;");
        headerInfo.getChildren().addAll(headerName, headerRole);

        HBox hSp = new HBox(); HBox.setHgrow(hSp, Priority.ALWAYS);
        Label onlineDot = new Label("● Online");
        onlineDot.setStyle("-fx-font-size:11px;-fx-text-fill:#10B981;");
        header.getChildren().addAll(avatar, headerInfo, hSp, onlineDot);

        // ── Messages area ──
        ScrollPane msgScroll = new ScrollPane();
        msgScroll.setFitToWidth(true);
        msgScroll.setStyle("-fx-background-color:transparent;-fx-background:#F4F6FA;-fx-border-color:transparent;");
        VBox.setVgrow(msgScroll, Priority.ALWAYS);

        VBox msgContainer = new VBox(8);
        msgContainer.setPadding(new Insets(16, 18, 16, 18));
        msgContainer.setStyle("-fx-background-color:#F4F6FA;");
        msgScroll.setContent(msgContainer);

        // ── Input area ──
        HBox inputArea = new HBox(10);
        inputArea.setPadding(new Insets(12, 18, 16, 18));
        inputArea.setAlignment(Pos.CENTER);
        inputArea.setStyle("-fx-background-color:#FFFFFF;-fx-border-color:#E5E7EB;-fx-border-width:1 0 0 0;");

        TextField msgField = new TextField();
        msgField.setPromptText("Type a message...");
        msgField.setStyle("-fx-background-color:#F9FAFB;-fx-text-fill:#1A1D2E;" +
                "-fx-prompt-text-fill:#9CA3AF;-fx-background-radius:22px;" +
                "-fx-border-color:#E5E7EB;-fx-border-radius:22px;-fx-border-width:1.5px;" +
                "-fx-padding:10 16 10 16;-fx-font-size:13px;");
        HBox.setHgrow(msgField, Priority.ALWAYS);

        Button sendBtn = new Button("Send");
        sendBtn.setStyle("-fx-background-color:#2563EB;-fx-text-fill:#FFFFFF;-fx-font-weight:bold;" +
                "-fx-font-size:13px;-fx-background-radius:22px;-fx-padding:10 22 10 22;-fx-cursor:hand;");

        inputArea.getChildren().addAll(msgField, sendBtn);

        // Load and display messages
        Runnable loadMessages = () -> {
            // Mark their messages to me as read
            chatService.markRead(otherId, myId);

            List<ChatMessage> msgs = chatService.getConversation(ownerId, customerId);
            msgContainer.getChildren().clear();

            if (msgs.isEmpty()) {
                Label empty = new Label("No messages yet. Say hello! 👋");
                empty.setStyle("-fx-text-fill:#D1D5DB;-fx-font-size:13px;-fx-alignment:center;");
                empty.setMaxWidth(Double.MAX_VALUE);
                empty.setAlignment(Pos.CENTER);
                msgContainer.getChildren().add(empty);
            } else {
                String lastDate = "";
                for (ChatMessage msg : msgs) {
                    boolean isMe = msg.getSenderId() == myId;

                    // Date separator
                    if (msg.getSentAt() != null) {
                        String msgDate = msg.getSentAt().format(
                                DateTimeFormatter.ofPattern("dd MMM yyyy"));
                        if (!msgDate.equals(lastDate)) {
                            lastDate = msgDate;
                            Label dateSep = new Label(msgDate);
                            dateSep.setStyle("-fx-font-size:11px;-fx-text-fill:#9CA3AF;-fx-alignment:center;" +
                                    "-fx-background-color:#E5E7EB;-fx-background-radius:20px;-fx-padding:3 12 3 12;");
                            HBox sepRow = new HBox(dateSep); sepRow.setAlignment(Pos.CENTER);
                            msgContainer.getChildren().add(sepRow);
                        }
                    }

                    msgContainer.getChildren().add(buildBubble(msg, isMe));
                }
            }

            // Auto-scroll to bottom
            javafx.application.Platform.runLater(() ->
                    msgScroll.setVvalue(1.0));
        };

        loadMessages.run();

        // Send handler
        Runnable doSend = () -> {
            String text = msgField.getText().trim();
            if (text.isEmpty()) return;
            try {
                chatService.sendMessage(myId, otherId, me.getRole(), text);
                msgField.clear();
                loadMessages.run();
            } catch (IllegalArgumentException ex) {
                // silently ignore empty messages
            }
        };

        sendBtn.setOnAction(e -> doSend.run());
        msgField.setOnAction(e -> doSend.run());

        // Auto-refresh every 3 seconds
        Timeline poller = new Timeline(new KeyFrame(Duration.seconds(3), e -> loadMessages.run()));
        poller.setCycleCount(Timeline.INDEFINITE);
        poller.play();
        pollerRef[0] = poller;

        panel.getChildren().addAll(header, msgScroll, inputArea);
        VBox.setVgrow(msgScroll, Priority.ALWAYS);
        return panel;
    }

    // ── Chat bubble builder ───────────────────────────────────────────────────
    private static HBox buildBubble(ChatMessage msg, boolean isMe) {
        HBox row = new HBox();
        row.setMaxWidth(Double.MAX_VALUE);

        VBox bubble = new VBox(4);
        bubble.setMaxWidth(460);

        Label msgLbl = new Label(msg.getMessage());
        msgLbl.setWrapText(true);
        msgLbl.setMaxWidth(440);
        msgLbl.setStyle("-fx-font-size:13px;-fx-text-fill:" + (isMe ? "#FFFFFF" : "#1A1D2E") + ";");

        String timeStr = msg.getSentAt() != null
                ? msg.getSentAt().format(TIME_FMT) : "";
        Label timeLbl = new Label(timeStr + (isMe ? (msg.isRead() ? "  ✓✓" : "  ✓") : ""));
        timeLbl.setStyle("-fx-font-size:10px;-fx-text-fill:" +
                (isMe ? "rgba(255,255,255,0.65)" : "#9CA3AF") + ";");
        timeLbl.setAlignment(isMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        bubble.setStyle(
                "-fx-background-color:" + (isMe ? "#2563EB" : "#FFFFFF") + ";" +
                        "-fx-background-radius:" + (isMe ? "16 16 4 16" : "16 16 16 4") + ";" +
                        "-fx-padding:10 14 8 14;" +
                        (isMe ? "" : "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.06),8,0,0,1);")
        );
        bubble.getChildren().addAll(msgLbl, timeLbl);

        if (isMe) {
            HBox spacer = new HBox(); HBox.setHgrow(spacer, Priority.ALWAYS);
            row.getChildren().addAll(spacer, bubble);
            row.setPadding(new Insets(2, 0, 2, 60));
        } else {
            HBox spacer = new HBox(); HBox.setHgrow(spacer, Priority.ALWAYS);
            row.getChildren().addAll(bubble, spacer);
            row.setPadding(new Insets(2, 60, 2, 0));
        }

        return row;
    }
}