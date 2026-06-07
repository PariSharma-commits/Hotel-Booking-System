package org.example;

import javafx.animation.*;
import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;

import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Main extends Application {

    // ── Data ──
    private final ObservableList<Room>           rooms          = FXCollections.observableArrayList();
    private final ObservableList<Customer>       customers      = FXCollections.observableArrayList();
    private final ObservableList<Booking>        activeBookings = FXCollections.observableArrayList();
    private final ObservableList<BookingHistory> bookingHistory = FXCollections.observableArrayList();
    private final ObservableList<MaintenanceLog> maintenanceLogs= FXCollections.observableArrayList();

    private final AtomicInteger customerIdCounter = new AtomicInteger(1);
    private final AtomicInteger bookingIdCounter  = new AtomicInteger(1);

    // ── Live stat labels (dashboard) ──
    private Label statOccupied, statAvailable, statMaint, statRevenue;

    // ─────────────────────────────────────────────────────
    @Override
    public void start(Stage stage) {
        stage.setTitle("NEXUS HOTEL — Management System");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setMaximized(true);

        // Seed sample data
        seedData();

        // Login screen first
        showLogin(stage);
        stage.show();
    }

    // ══════════════════════════════════════════════
    //  LOGIN SCREEN
    // ══════════════════════════════════════════════
    private void showLogin(Stage stage) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color:#07071a;");

        // Grid bg canvas
        Canvas grid = new Canvas(1920, 1080);
        GraphicsContext gc = grid.getGraphicsContext2D();
        gc.setStroke(Color.web("#6c63ff", 0.07));
        gc.setLineWidth(0.5);
        for (int x = 0; x < 1920; x += 50) gc.strokeLine(x, 0, x, 1080);
        for (int y = 0; y < 1080; y += 50) gc.strokeLine(0, y, 1920, y);
        root.getChildren().add(grid);

        // Glow orbs
        Circle o1 = new Circle(280, Color.web("#6c63ff", 0.14));
        o1.setEffect(new GaussianBlur(110));
        o1.setTranslateX(-380); o1.setTranslateY(-160);
        Circle o2 = new Circle(220, Color.web("#00d4ff", 0.10));
        o2.setEffect(new GaussianBlur(90));
        o2.setTranslateX(380); o2.setTranslateY(200);
        root.getChildren().addAll(o1, o2);

        // Card
        VBox card = new VBox(0);
        card.setAlignment(Pos.TOP_CENTER);
        card.setMaxWidth(420);
        card.setStyle(
                "-fx-background-color:rgba(13,13,43,0.95);" +
                        "-fx-border-color:rgba(108,99,255,0.45);" +
                        "-fx-border-width:1;" +
                        "-fx-border-radius:18;" +
                        "-fx-background-radius:18;" +
                        "-fx-padding:50 44 40 44;" +
                        "-fx-effect:dropshadow(gaussian,rgba(108,99,255,0.3),50,0,0,0);"
        );

        Label logoLbl = new Label("NEXUS");
        logoLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 50));
        logoLbl.setStyle("-fx-text-fill:white;-fx-letter-spacing:14;");

        Label subLbl = new Label("H O T E L   S Y S T E M");
        subLbl.setFont(Font.font("Courier New", 10));
        subLbl.setStyle("-fx-text-fill:rgba(108,99,255,0.9);-fx-letter-spacing:3;");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:rgba(108,99,255,0.3);");
        VBox.setMargin(sep, new Insets(26, 0, 26, 0));

        TextField userField = loginField("Username");
        VBox.setMargin(userField, new Insets(0, 0, 14, 0));
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.setStyle(loginFieldStyle());
        VBox.setMargin(passField, new Insets(0, 0, 24, 0));

        Label errLbl = new Label("");
        errLbl.setFont(Font.font("Courier New", 11));
        errLbl.setStyle("-fx-text-fill:#ff4757;");

        Button loginBtn = new Button("⚡  ENTER SYSTEM");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setFont(Font.font("Courier New", FontWeight.BOLD, 13));
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setStyle(loginBtn.getStyle() +
                "-fx-padding:15;-fx-background-radius:9;-fx-border-radius:9;-fx-letter-spacing:2;");

        Label hint = new Label("user: admin   |   pass: 1234");
        hint.setFont(Font.font("Courier New", 9));
        hint.setStyle("-fx-text-fill:rgba(255,255,255,0.16);");
        VBox.setMargin(hint, new Insets(14, 0, 0, 0));

        card.getChildren().addAll(logoLbl, subLbl, sep,
                fieldLabel("USERNAME"), userField,
                fieldLabel("PASSWORD"), passField,
                errLbl, loginBtn, hint);
        root.getChildren().add(card);

        loginBtn.setOnAction(e -> {
            String user = userField.getText().trim();
            String pass = passField.getText().trim();

            // Allow both admin and customer with password 1234
            if (("admin".equals(user) || "customer".equals(user)) && "1234".equals(pass)) {

                // Optional: Store current user role for future role-based features
                // String currentUserRole = user;

                showMainApp(stage);
            } else {
                errLbl.setText("⚠  Invalid credentials");
                TranslateTransition tt = new TranslateTransition(Duration.millis(55), card);
                tt.setByX(10); tt.setCycleCount(6); tt.setAutoReverse(true); tt.play();
            }
        });
        passField.setOnAction(e -> loginBtn.fire());

        ScaleTransition pulse = new ScaleTransition(Duration.seconds(4), o1);
        pulse.setFromX(1); pulse.setToX(1.28); pulse.setFromY(1); pulse.setToY(1.28);
        pulse.setAutoReverse(true); pulse.setCycleCount(Animation.INDEFINITE); pulse.play();

        stage.setScene(new Scene(root, 1280, 800));
    }

    // ══════════════════════════════════════════════
    //  MAIN APP LAYOUT
    // ══════════════════════════════════════════════
    private void showMainApp(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:#07071a;");

        // Sidebar
        root.setLeft(buildSidebar(stage, root));

        // Top bar
        root.setTop(buildTopBar());

        // Default to Dashboard
        root.setCenter(buildDashboard());

        Scene scene = new Scene(root, 1280, 800);
        try {
            scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        } catch (Exception ignored) {}
        stage.setScene(scene);
    }

    // ── SIDEBAR ──
    private VBox buildSidebar(Stage stage, BorderPane root) {
        VBox sb = new VBox(3);
        sb.setPrefWidth(210);
        sb.setStyle(
                "-fx-background-color:rgba(10,10,32,0.98);" +
                        "-fx-border-color:rgba(108,99,255,0.18);" +
                        "-fx-border-width:0 1 0 0;" +
                        "-fx-padding:22 10 20 10;"
        );

        // Logo
        VBox logoBox = new VBox(2);
        logoBox.setAlignment(Pos.CENTER);
        VBox.setMargin(logoBox, new Insets(0, 0, 22, 0));
        Label logo = new Label("NEXUS");
        logo.setFont(Font.font("Courier New", FontWeight.BOLD, 26));
        logo.setStyle("-fx-text-fill:white;-fx-letter-spacing:7;");
        Label logoSub = new Label("HOTEL");
        logoSub.setFont(Font.font("Courier New", 9));
        logoSub.setStyle("-fx-text-fill:rgba(108,99,255,0.8);-fx-letter-spacing:5;");
        Separator logDiv = new Separator();
        logDiv.setStyle("-fx-background-color:rgba(108,99,255,0.22);");
        VBox.setMargin(logDiv, new Insets(8, 0, 0, 0));
        logoBox.getChildren().addAll(logo, logoSub, logDiv);

        // Nav buttons
        Button[] navBtns = {
                navBtn("⬡  Dashboard"),
                navBtn("⬡  Rooms"),
                navBtn("⬡  Customers"),
                navBtn("⬡  Bookings"),
                navBtn("⬡  History"),
                navBtn("⬡  Floor Map"),
                navBtn("⬡  Maintenance"),
        };

        Label sec1 = sideSection("MAIN");
        Label sec2 = sideSection("OPERATIONS");
        Label sec3 = sideSection("MANAGEMENT");

        navBtns[0].setOnAction(e -> { setActive(navBtns, navBtns[0]); root.setCenter(buildDashboard()); });
        navBtns[1].setOnAction(e -> { setActive(navBtns, navBtns[1]); root.setCenter(buildRoomTab()); });
        navBtns[2].setOnAction(e -> { setActive(navBtns, navBtns[2]); root.setCenter(buildCustomerTab()); });
        navBtns[3].setOnAction(e -> { setActive(navBtns, navBtns[3]); root.setCenter(buildBookingTab()); });
        navBtns[4].setOnAction(e -> { setActive(navBtns, navBtns[4]); root.setCenter(buildHistoryTab()); });
        navBtns[5].setOnAction(e -> { setActive(navBtns, navBtns[5]); root.setCenter(buildFloorMapTab()); });
        navBtns[6].setOnAction(e -> { setActive(navBtns, navBtns[6]); root.setCenter(buildMaintenanceTab()); });

        setActive(navBtns, navBtns[0]);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("⏻  Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setFont(Font.font("Courier New", 11));
        logoutBtn.setStyle(
                "-fx-background-color:rgba(255,71,87,0.1);-fx-border-color:rgba(255,71,87,0.4);" +
                        "-fx-border-width:1;-fx-border-radius:8;-fx-text-fill:#ff4757;-fx-padding:9;-fx-cursor:hand;"
        );
        logoutBtn.setOnAction(e -> showLogin(stage));

        sb.getChildren().addAll(logoBox, sec1, navBtns[0],
                sec2, navBtns[1], navBtns[2], navBtns[3], navBtns[4],
                sec3, navBtns[5], navBtns[6],
                spacer, logoutBtn);
        return sb;
    }

    // ── TOP BAR ──
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_RIGHT);
        bar.setStyle(
                "-fx-background-color:rgba(10,10,32,0.98);" +
                        "-fx-border-color:rgba(108,99,255,0.18);" +
                        "-fx-border-width:0 0 1 0;" +
                        "-fx-padding:10 20;"
        );

        Label onlineLbl = new Label("● SYSTEM ONLINE");
        onlineLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 10));
        onlineLbl.setStyle("-fx-text-fill:#10f28b;-fx-letter-spacing:2;");

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        Label clockLbl = new Label();
        clockLbl.setFont(Font.font("Courier New", 11));
        clockLbl.setStyle("-fx-text-fill:rgba(255,255,255,0.38);");
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), ev ->
                clockLbl.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE dd MMM yyyy   HH:mm:ss")))
        ));
        clock.setCycleCount(Animation.INDEFINITE); clock.play();

        bar.getChildren().addAll(onlineLbl, sp, clockLbl);
        return bar;
    }

    // ══════════════════════════════════════════════
    //  DASHBOARD
    // ══════════════════════════════════════════════
    private Node buildDashboard() {
        VBox root = new VBox(20);
        root.setStyle("-fx-background-color:#07071a;-fx-padding:28;");

        Label title = sectionTitle("COMMAND CENTER  //  LIVE OVERVIEW");

        // KPI Row
        HBox kpiRow = new HBox(14);
        long occupied  = rooms.stream().filter(r -> "Occupied".equals(r.getStatus())).count();
        long available = rooms.stream().filter(r -> "Available".equals(r.getStatus())).count();
        long maint     = rooms.stream().filter(r -> "Maintenance".equals(r.getStatus())).count();
        double rev     = bookingHistory.stream().mapToDouble(BookingHistory::getTotalAmount).sum();

        statOccupied  = bigStatLabel(String.valueOf(occupied),  "#ff4757");
        statAvailable = bigStatLabel(String.valueOf(available), "#10f28b");
        statMaint     = bigStatLabel(String.valueOf(maint),     "#ffb800");
        statRevenue   = bigStatLabel("₹" + fmtShort(rev),      "#00d4ff");

        VBox s1 = kpiCard("OCCUPIED",  statOccupied,  "#ff4757");
        VBox s2 = kpiCard("AVAILABLE", statAvailable, "#10f28b");
        VBox s3 = kpiCard("MAINTENANCE",statMaint,    "#ffb800");
        VBox s4 = kpiCard("REVENUE",   statRevenue,   "#00d4ff");
        for (VBox v : new VBox[]{s1,s2,s3,s4}) HBox.setHgrow(v, Priority.ALWAYS);
        kpiRow.getChildren().addAll(s1, s2, s3, s4);

        // Middle row
        HBox mid = new HBox(14);
        mid.setPrefHeight(280);
        VBox occupancyCard = buildOccupancyCard();
        VBox activityCard  = buildActivityCard();
        HBox.setHgrow(occupancyCard, Priority.ALWAYS);
        HBox.setHgrow(activityCard,  Priority.ALWAYS);
        mid.getChildren().addAll(occupancyCard, activityCard);

        // Room type bar chart
        VBox chartCard = buildTypeBarChart();

        root.getChildren().addAll(title, kpiRow, mid, chartCard);

        ScrollPane sp = new ScrollPane(root);
        sp.setStyle("-fx-background-color:#07071a;-fx-background:#07071a;-fx-border-color:transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return sp;
    }

    private VBox kpiCard(String label, Label valLbl, String color) {
        VBox c = new VBox(6);
        c.setAlignment(Pos.CENTER);
        c.setPrefHeight(110);
        c.setStyle(
                "-fx-background-color:rgba(255,255,255,0.035);" +
                        "-fx-border-color:" + color + "44;" +
                        "-fx-border-width:1;" +
                        "-fx-border-radius:14;" +
                        "-fx-background-radius:14;" +
                        "-fx-padding:20 10;"
        );
        Label lbl = new Label(label);
        lbl.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        lbl.setStyle("-fx-text-fill:rgba(255,255,255,0.38);-fx-letter-spacing:2;");
        c.getChildren().addAll(valLbl, lbl);
        return c;
    }

    private Label bigStatLabel(String val, String color) {
        Label l = new Label(val);
        l.setFont(Font.font("Courier New", FontWeight.BOLD, 30));
        l.setStyle("-fx-text-fill:" + color + ";");
        return l;
    }

    private VBox buildOccupancyCard() {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setStyle(darkCard());

        Label t = sectionTitle("OCCUPANCY");

        long occ = rooms.stream().filter(r -> "Occupied".equals(r.getStatus())).count();
        double pct = rooms.isEmpty() ? 0 : occ * 100.0 / rooms.size();

        Canvas arc = new Canvas(160, 160);
        drawArc(arc, pct);

        Label pctLbl = new Label(String.format("%.0f%%", pct));
        pctLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 32));
        pctLbl.setStyle("-fx-text-fill:white;");

        Label sub = mutedLabel(occ + " of " + rooms.size() + " rooms occupied");

        card.getChildren().addAll(t, arc, sub);
        return card;
    }

    private void drawArc(Canvas c, double pct) {
        GraphicsContext gc = c.getGraphicsContext2D();
        double cx = 80, cy = 80, r = 56;
        gc.setStroke(Color.web("#6c63ff", 0.14));
        gc.setLineWidth(12);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.strokeArc(cx-r, cy-r, r*2, r*2, -220, 260, javafx.scene.shape.ArcType.OPEN);
        gc.setStroke(Color.web("#6c63ff"));
        double sweep = pct / 100.0 * 260;
        if (sweep > 0)
            gc.strokeArc(cx-r, cy-r, r*2, r*2, -220+(260-sweep), sweep, javafx.scene.shape.ArcType.OPEN);
        gc.setFill(Color.web("white", 0.85));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 20));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(String.format("%.0f%%", pct), cx, cy);
    }

    private VBox buildActivityCard() {
        VBox card = new VBox(10);
        card.setStyle(darkCard());
        Label t = sectionTitle("RECENT ACTIVITY");
        ObservableList<String> log = FXCollections.observableArrayList();
        log.add(now() + "  System started");
        log.add(now() + "  " + rooms.size() + " rooms loaded");
        log.add(now() + "  " + customers.size() + " customers loaded");
        ListView<String> lv = new ListView<>(log);
        lv.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;-fx-font-family:'Courier New';-fx-font-size:11;");
        lv.setPrefHeight(200);
        VBox.setVgrow(lv, Priority.ALWAYS);
        card.getChildren().addAll(t, lv);
        return card;
    }

    private VBox buildTypeBarChart() {
        VBox card = new VBox(14);
        card.setStyle(darkCard());
        Label t = sectionTitle("ROOMS BY TYPE");

        String[] types  = {"Standard","Deluxe","Suite","VIP"};
        String[] colors = {"#6c63ff","#00d4ff","#10f28b","#ffb800"};

        HBox bars = new HBox(20);
        bars.setAlignment(Pos.BOTTOM_LEFT);
        bars.setPrefHeight(120);

        for (int i = 0; i < types.length; i++) {
            final String ty = types[i];
            long cnt = rooms.stream().filter(r -> r.getType().equals(ty)).count();
            double h = cnt == 0 ? 8 : cnt * 25.0;
            VBox bar = new VBox(4);
            bar.setAlignment(Pos.BOTTOM_CENTER);
            Label cntLbl = new Label(cnt + "");
            cntLbl.setFont(Font.font("Courier New", 10));
            cntLbl.setStyle("-fx-text-fill:rgba(255,255,255,0.45);");
            Region rect = new Region();
            rect.setPrefWidth(70); rect.setPrefHeight(h);
            rect.setStyle("-fx-background-color:" + colors[i] + ";-fx-background-radius:4 4 0 0;");
            Label lbl = new Label(ty);
            lbl.setFont(Font.font("Courier New", FontWeight.BOLD, 10));
            lbl.setStyle("-fx-text-fill:white;");
            bar.getChildren().addAll(cntLbl, rect, lbl);
            bars.getChildren().add(bar);
        }
        card.getChildren().addAll(t, bars);
        return card;
    }

    // ══════════════════════════════════════════════
    //  ROOM TAB
    // ══════════════════════════════════════════════
    private Node buildRoomTab() {
        VBox root = new VBox(18);
        root.setStyle("-fx-background-color:#07071a;-fx-padding:28;");

        Label title = sectionTitle("ROOM MANAGEMENT");

        // Add room form card
        VBox formCard = new VBox(14);
        formCard.setStyle(darkCard());
        Label formTitle = sectionTitle("ADD NEW ROOM");

        HBox row = new HBox(12);
        TextField numF   = darkField("Room Number");
        ComboBox<String> typeBox = darkCombo("Standard","Deluxe","Suite","VIP");
        TextField priceF = darkField("Price/Night (₹)");
        numF.setPrefWidth(130); priceF.setPrefWidth(160);
        HBox.setHgrow(typeBox, Priority.ALWAYS);

        Button addBtn = primaryBtn("＋  ADD ROOM");
        Label msg = msgLabel("");

        addBtn.setOnAction(e -> {
            try {
                int num = Integer.parseInt(numF.getText().trim());
                double price = Double.parseDouble(priceF.getText().trim());
                if (rooms.stream().anyMatch(r -> r.getRoomNumber() == num)) {
                    setMsg(msg, "⚠ Room " + num + " already exists", false); return;
                }
                rooms.add(new Room(num, typeBox.getValue(), price, "Available"));
                setMsg(msg, "✓ Room " + num + " added", true);
                numF.clear(); priceF.clear();
            } catch (NumberFormatException ex) { setMsg(msg, "⚠ Invalid number/price", false); }
        });

        row.getChildren().addAll(numF, typeBox, priceF, addBtn);
        formCard.getChildren().addAll(formTitle, row, msg);

        // Table card
        VBox tableCard = new VBox(14);
        tableCard.setStyle(darkCard());
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = sectionTitle("ALL ROOMS");

        // Search + filter
        HBox searchRow = new HBox(10);
        TextField search = darkField("Search room number or type...");
        HBox.setHgrow(search, Priority.ALWAYS);
        ComboBox<String> filterBox = darkCombo("All","Available","Occupied","Maintenance");

        TableView<Room> table = buildRoomTable();
        search.textProperty().addListener((ob, o, v) -> filterRoomTable(table, v, filterBox.getValue()));
        filterBox.setOnAction(e -> filterRoomTable(table, search.getText(), filterBox.getValue()));
        searchRow.getChildren().addAll(search, filterBox);

        // Action buttons
        HBox actRow = new HBox(10);
        Button markAvail = ghostBtn("✅ Mark Available");
        Button markMaint = ghostBtn("🔧 Maintenance");
        Button deleteBtn = dangerBtn("✕  Delete");

        markAvail.setOnAction(e -> {
            Room r = table.getSelectionModel().getSelectedItem();
            if (r != null) { r.setStatus("Available"); table.refresh(); }
        });
        markMaint.setOnAction(e -> {
            Room r = table.getSelectionModel().getSelectedItem();
            if (r != null && !"Occupied".equals(r.getStatus())) { r.setStatus("Maintenance"); table.refresh(); }
            else if (r != null) showAlert("⚠ Cannot mark occupied room as maintenance.", false);
        });
        deleteBtn.setOnAction(e -> {
            Room r = table.getSelectionModel().getSelectedItem();
            if (r == null) return;
            if ("Occupied".equals(r.getStatus())) { showAlert("⚠ Cannot delete occupied room.", false); return; }
            confirmDialog("Delete Room " + r.getRoomNumber() + "?", () -> rooms.remove(r));
        });
        actRow.getChildren().addAll(markAvail, markMaint, deleteBtn);

        tableCard.getChildren().addAll(tableTitle, searchRow, table, actRow);
        VBox.setVgrow(table, Priority.ALWAYS);

        root.getChildren().addAll(title, formCard, tableCard);

        ScrollPane sp = scrollWrap(root);
        return sp;
    }

    private TableView<Room> buildRoomTable() {
        TableView<Room> t = new TableView<>(rooms);
        styleTable(t);

        TableColumn<Room,Integer> numCol = col("ROOM #", 80);
        numCol.setCellValueFactory(d -> d.getValue().roomNumberProperty().asObject());

        TableColumn<Room,String> typeCol = col("TYPE", 100);
        typeCol.setCellValueFactory(d -> d.getValue().typeProperty());

        TableColumn<Room,Double> priceCol = col("PRICE/NIGHT", 130);
        priceCol.setCellValueFactory(d -> d.getValue().priceProperty().asObject());
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v,empty);
                setText(empty||v==null ? null : "₹"+String.format("%.0f",v));
                setStyle("-fx-text-fill:white;-fx-font-family:'Courier New';");
            }
        });

        TableColumn<Room,String> statusCol = col("STATUS", 130);
        statusCol.setCellValueFactory(d -> d.getValue().statusProperty());
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty||item==null) { setGraphic(null); return; }
                String color = switch (item) {
                    case "Available"   -> "#10f28b";
                    case "Occupied"    -> "#ff4757";
                    case "Maintenance" -> "#ffb800";
                    default -> "white";
                };
                Label badge = new Label(item);
                badge.setFont(Font.font("Courier New", FontWeight.BOLD, 10));
                badge.setStyle("-fx-background-color:"+color+"22;-fx-border-color:"+color+";-fx-border-width:1;" +
                        "-fx-border-radius:20;-fx-text-fill:"+color+";-fx-padding:3 10;");
                setGraphic(badge); setText(null);
            }
        });

        t.getColumns().addAll(numCol, typeCol, priceCol, statusCol);
        t.setPrefHeight(340);
        return t;
    }

    private void filterRoomTable(TableView<Room> t, String text, String status) {
        t.setItems(rooms.filtered(r -> {
            boolean matchText = text==null||text.isEmpty()
                    || String.valueOf(r.getRoomNumber()).contains(text)
                    || r.getType().toLowerCase().contains(text.toLowerCase());
            boolean matchStatus = "All".equals(status)||status==null || r.getStatus().equals(status);
            return matchText && matchStatus;
        }));
    }

    // ══════════════════════════════════════════════
    //  CUSTOMER TAB
    // ══════════════════════════════════════════════
    private Node buildCustomerTab() {
        VBox root = new VBox(18);
        root.setStyle("-fx-background-color:#07071a;-fx-padding:28;");
        root.getChildren().add(sectionTitle("CUSTOMER MANAGEMENT"));

        // Form
        VBox formCard = new VBox(14);
        formCard.setStyle(darkCard());
        formCard.getChildren().add(sectionTitle("REGISTER CUSTOMER"));

        HBox r1 = new HBox(12);
        TextField nameF  = darkField("Full Name");
        TextField phoneF = darkField("Phone Number");
        TextField emailF = darkField("Email Address");
        HBox.setHgrow(nameF, Priority.ALWAYS);
        HBox.setHgrow(emailF, Priority.ALWAYS);
        r1.getChildren().addAll(nameF, phoneF, emailF);

        Button addBtn = primaryBtn("＋  ADD CUSTOMER");
        Label msg = msgLabel("");

        addBtn.setOnAction(e -> {
            if (nameF.getText().isBlank()||phoneF.getText().isBlank()) {
                setMsg(msg,"⚠ Name and phone required",false); return;
            }
            customers.add(new Customer(customerIdCounter.getAndIncrement(),
                    nameF.getText().trim(), phoneF.getText().trim(), emailF.getText().trim()));
            setMsg(msg,"✓ Customer added",true);
            nameF.clear(); phoneF.clear(); emailF.clear();
        });

        formCard.getChildren().addAll(r1, addBtn, msg);

        // Table
        VBox tableCard = new VBox(14);
        tableCard.setStyle(darkCard());
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        tableCard.getChildren().add(sectionTitle("GUEST REGISTRY"));

        TextField search = darkField("Search by name or phone…");
        TableView<Customer> table = buildCustomerTable();
        search.textProperty().addListener((ob,o,v) ->
                table.setItems(customers.filtered(c ->
                        v==null||v.isEmpty() ||
                                c.getName().toLowerCase().contains(v.toLowerCase()) ||
                                c.getPhone().contains(v)
                ))
        );

        HBox actRow = new HBox(10);
        Button delBtn = dangerBtn("✕  Delete");
        delBtn.setOnAction(e -> {
            Customer c = table.getSelectionModel().getSelectedItem();
            if (c==null) return;
            boolean hasBooking = activeBookings.stream().anyMatch(b -> b.getCustomer()==c);
            if (hasBooking) { showAlert("⚠ Customer has active booking. Checkout first.",false); return; }
            confirmDialog("Delete customer " + c.getName() + "?", () -> customers.remove(c));
        });
        actRow.getChildren().add(delBtn);

        tableCard.getChildren().addAll(search, table, actRow);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().addAll(formCard, tableCard);
        return scrollWrap(root);
    }

    private TableView<Customer> buildCustomerTable() {
        TableView<Customer> t = new TableView<>(customers);
        styleTable(t);

        TableColumn<Customer,Integer> idCol = col("ID", 60);
        idCol.setCellValueFactory(d -> d.getValue().idProperty().asObject());

        TableColumn<Customer,String> nameCol = col("NAME", 160);
        nameCol.setCellValueFactory(d -> d.getValue().nameProperty());

        TableColumn<Customer,String> phoneCol = col("PHONE", 130);
        phoneCol.setCellValueFactory(d -> d.getValue().phoneProperty());

        TableColumn<Customer,String> emailCol = col("EMAIL", 200);
        emailCol.setCellValueFactory(d -> d.getValue().emailProperty());

        TableColumn<Customer,Integer> ptsCol = col("POINTS", 90);
        ptsCol.setCellValueFactory(d -> d.getValue().loyaltyPointsProperty().asObject());

        TableColumn<Customer,String> tierCol = col("TIER", 100);
        tierCol.setCellValueFactory(d -> d.getValue().tierProperty());
        tierCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item,empty);
                if (empty||item==null) { setGraphic(null); return; }
                String color = switch (item) {
                    case "Platinum" -> "#a855f7";
                    case "Gold"     -> "#ffb800";
                    default         -> "#c0c0c0";
                };
                Label b = new Label(item);
                b.setFont(Font.font("Courier New", FontWeight.BOLD, 10));
                b.setStyle("-fx-background-color:"+color+"22;-fx-border-color:"+color+";-fx-border-width:1;" +
                        "-fx-border-radius:20;-fx-text-fill:"+color+";-fx-padding:3 10;");
                setGraphic(b); setText(null);
            }
        });

        t.getColumns().addAll(idCol, nameCol, phoneCol, emailCol, ptsCol, tierCol);
        t.setPrefHeight(320);
        return t;
    }

    // ══════════════════════════════════════════════
    //  BOOKING TAB
    // ══════════════════════════════════════════════
    private Node buildBookingTab() {
        VBox root = new VBox(18);
        root.setStyle("-fx-background-color:#07071a;-fx-padding:28;");
        root.getChildren().add(sectionTitle("BOOKING SYSTEM"));

        // New booking card
        VBox newCard = new VBox(14);
        newCard.setStyle(darkCard());
        newCard.getChildren().add(sectionTitle("NEW BOOKING"));

        ComboBox<Customer> custBox = new ComboBox<>(customers);
        custBox.setPromptText("Select Customer");
        custBox.setMaxWidth(Double.MAX_VALUE);
        styleCombo(custBox);
        custBox.setButtonCell(customerCell()); custBox.setCellFactory(lv -> customerCell());

        ComboBox<Room> roomBox = new ComboBox<>(rooms);
        roomBox.setPromptText("Select Available Room");
        roomBox.setMaxWidth(Double.MAX_VALUE);
        styleCombo(roomBox);
        roomBox.setButtonCell(roomCell()); roomBox.setCellFactory(lv -> roomCell());

        CheckBox redeemBox = new CheckBox("Redeem 500 pts  →  ₹250 off");
        redeemBox.setStyle("-fx-text-fill:rgba(255,255,255,0.65);-fx-font-family:'Courier New';-fx-font-size:12;");

        Label previewLbl = new Label("");
        previewLbl.setFont(Font.font("Courier New", 11));
        previewLbl.setStyle("-fx-text-fill:#00d4ff;");

        Button bookBtn = primaryBtn("✓  CONFIRM BOOKING");
        Label msg = msgLabel("");

        bookBtn.setOnAction(e -> {
            Customer cust = custBox.getValue();
            Room room = roomBox.getValue();
            if (cust==null||room==null) { setMsg(msg,"⚠ Select customer and room",false); return; }
            if (!"Available".equals(room.getStatus())) { setMsg(msg,"⚠ Room "+room.getRoomNumber()+" is "+room.getStatus(),false); return; }
            if (activeBookings.stream().anyMatch(b -> b.getCustomer()==cust)) {
                setMsg(msg,"⚠ Customer already has active booking",false); return;
            }
            double disc = 0;
            if (redeemBox.isSelected()) {
                if (cust.getLoyaltyPoints()<500) { setMsg(msg,"⚠ Need 500 points to redeem",false); return; }
                disc=250; cust.setLoyaltyPoints(cust.getLoyaltyPoints()-500);
            }
            Booking bk = new Booking(bookingIdCounter.getAndIncrement(), cust, room, LocalDateTime.now());
            bk.setDiscountApplied(disc);
            room.setStatus("Occupied");
            activeBookings.add(bk);
            setMsg(msg,"✓ Booking #"+bk.getBookingId()+" confirmed",true);
            custBox.setValue(null); roomBox.setValue(null); redeemBox.setSelected(false);
        });

        HBox selRow = new HBox(12);
        HBox.setHgrow(custBox, Priority.ALWAYS); HBox.setHgrow(roomBox, Priority.ALWAYS);
        selRow.getChildren().addAll(custBox, roomBox);
        newCard.getChildren().addAll(selRow, redeemBox, bookBtn, msg);

        // Active bookings
        VBox activeCard = new VBox(14);
        activeCard.setStyle(darkCard());
        VBox.setVgrow(activeCard, Priority.ALWAYS);
        activeCard.getChildren().add(sectionTitle("ACTIVE BOOKINGS"));

        TableView<Booking> table = buildBookingTable();

        Button checkoutBtn = dangerBtn("⬆  CHECKOUT SELECTED");
        checkoutBtn.setOnAction(e -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel!=null) performCheckout(sel);
        });

        activeCard.getChildren().addAll(table, checkoutBtn);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().addAll(newCard, activeCard);
        return scrollWrap(root);
    }

    private TableView<Booking> buildBookingTable() {
        TableView<Booking> t = new TableView<>(activeBookings);
        styleTable(t);

        TableColumn<Booking,Integer> idCol = col("BOOKING #",100);
        idCol.setCellValueFactory(d -> d.getValue().bookingIdProperty().asObject());

        TableColumn<Booking,String> custCol = col("CUSTOMER",160);
        custCol.setCellValueFactory(d -> d.getValue().customerNameProperty());

        TableColumn<Booking,Integer> rmCol = col("ROOM",80);
        rmCol.setCellValueFactory(d -> d.getValue().roomNumberProperty().asObject());

        TableColumn<Booking,String> ciCol = col("CHECK-IN",170);
        ciCol.setCellValueFactory(d -> d.getValue().checkInStringProperty());

        t.getColumns().addAll(idCol, custCol, rmCol, ciCol);
        t.setPrefHeight(260);
        return t;
    }

    private void performCheckout(Booking booking) {
        LocalDateTime now = LocalDateTime.now();
        long days = Math.max(1, ChronoUnit.DAYS.between(booking.getCheckInTime(), now));
        double ppd = booking.getRoom().getPrice();
        double sub = days * ppd;
        double disc = booking.getDiscountApplied();
        double afterDisc = sub - disc;
        double gst = afterDisc * 0.18;
        double total = afterDisc + gst;
        int pts = (int) total;

        booking.getCustomer().addLoyaltyPoints(pts);
        String ci = booking.getCheckInTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String co = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        bookingHistory.add(new BookingHistory(booking.getCustomer().getName(), booking.getRoom().getRoomNumber(), ci, co, total));
        booking.getRoom().setStatus("Available");
        activeBookings.remove(booking);
        showInvoice(booking, days, ppd, sub, disc, gst, total, pts);
    }

    private void showInvoice(Booking bk, long days, double ppd, double sub, double disc, double gst, double total, int pts) {
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        s.setTitle("Invoice  —  #" + bk.getBookingId());

        VBox root = new VBox(0);
        root.setStyle("-fx-background-color:#07071a;");
        root.setPrefWidth(520);

        // Header
        VBox header = new VBox(4);
        header.setAlignment(Pos.CENTER);
        header.setStyle(
                "-fx-background-color:rgba(108,99,255,0.12);" +
                        "-fx-border-color:rgba(108,99,255,0.35);" +
                        "-fx-border-width:0 0 1 0;" +
                        "-fx-padding:30 40;"
        );
        Label hn = new Label("NEXUS HOTEL");
        hn.setFont(Font.font("Courier New", FontWeight.BOLD, 30));
        hn.setStyle("-fx-text-fill:white;-fx-letter-spacing:8;");
        Label ha = new Label("123 Cyber Tower, Bengaluru — 560001");
        ha.setFont(Font.font("Courier New", 10));
        ha.setStyle("-fx-text-fill:rgba(255,255,255,0.4);");
        Label inv = new Label("TAX INVOICE");
        inv.setFont(Font.font("Courier New", FontWeight.BOLD, 12));
        inv.setStyle("-fx-text-fill:#6c63ff;-fx-letter-spacing:4;-fx-padding:6 0 0 0;");
        header.getChildren().addAll(hn, ha, inv);

        // Details grid
        VBox details = new VBox(0);
        details.setStyle("-fx-padding:24 40 8 40;");
        HBox twoCol = new HBox(40);
        VBox left = new VBox(8);
        left.getChildren().addAll(
                invRow("GUEST",    bk.getCustomer().getName()),
                invRow("PHONE",    bk.getCustomer().getPhone()),
                invRow("BOOKING #","#"+bk.getBookingId())
        );
        VBox right = new VBox(8);
        right.getChildren().addAll(
                invRow("ROOM",     String.valueOf(bk.getRoom().getRoomNumber())+" ("+bk.getRoom().getType()+")"),
                invRow("NIGHTS",   String.valueOf(days)),
                invRow("RATE",     "₹"+String.format("%.0f",ppd)+"/night")
        );
        twoCol.getChildren().addAll(left, right);
        details.getChildren().add(twoCol);

        // Line items
        Separator s1 = invSep();
        VBox items = new VBox(0);
        items.setStyle("-fx-padding:4 40;");
        items.getChildren().addAll(
                invHeader(),
                invItem("Room Charges ("+days+" nights × ₹"+String.format("%.0f",ppd)+")", sub)
        );

        // Totals
        Separator s2 = invSep();
        VBox totals = new VBox(7);
        totals.setStyle("-fx-padding:10 40;");
        if (disc>0) totals.getChildren().add(totalRow("Discount (Loyalty Points)", "-₹"+fmt(disc), false));
        totals.getChildren().add(totalRow("GST (18%)", "₹"+fmt(gst), false));

        Separator s3 = invSep();
        Label grandTotal = new Label("GRAND TOTAL:   ₹" + fmt(total));
        grandTotal.setFont(Font.font("Courier New", FontWeight.BOLD, 22));
        grandTotal.setStyle("-fx-text-fill:#00d4ff;-fx-padding:8 40;");

        Label ptsEarned = new Label("🏆  Loyalty Points Earned:  +" + pts + "  pts   |   Balance: " + bk.getCustomer().getLoyaltyPoints() + "  |  Tier: " + bk.getCustomer().getTier());
        ptsEarned.setFont(Font.font("Courier New", 11));
        ptsEarned.setStyle("-fx-text-fill:#ffb800;-fx-padding:0 40;");

        // Footer
        VBox footer = new VBox(4);
        footer.setAlignment(Pos.CENTER);
        footer.setStyle(
                "-fx-background-color:rgba(255,255,255,0.02);" +
                        "-fx-border-color:rgba(108,99,255,0.18);" +
                        "-fx-border-width:1 0 0 0;" +
                        "-fx-padding:18;"
        );
        Label ty = new Label("Thank you for staying at NEXUS HOTEL  🙏");
        ty.setFont(Font.font("Courier New", 12));
        ty.setStyle("-fx-text-fill:rgba(255,255,255,0.45);");
        Label gstIn = new Label("GSTIN: 29AABCU9603R1ZX  |  nexushotel.in  |  +91 80 1234 5678");
        gstIn.setFont(Font.font("Courier New", 9));
        gstIn.setStyle("-fx-text-fill:rgba(255,255,255,0.2);");
        footer.getChildren().addAll(ty, gstIn);

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setStyle("-fx-padding:14 40;");
        Button closeBtn = ghostBtn("✕  Close");
        closeBtn.setOnAction(ev -> s.close());
        btnRow.getChildren().add(closeBtn);

        root.getChildren().addAll(header, details, s1, items, s2, totals, s3, grandTotal, ptsEarned, footer, btnRow);

        ScrollPane sp = new ScrollPane(root);
        sp.setStyle("-fx-background:#07071a;-fx-background-color:#07071a;");
        sp.setFitToWidth(true);
        s.setScene(new Scene(sp, 560, 680));

        try { s.getScene().getStylesheets().add(getClass().getResource("/style.css").toExternalForm()); }
        catch (Exception ignored) {}
        s.show();
    }

    // ══════════════════════════════════════════════
    //  HISTORY TAB
    // ══════════════════════════════════════════════
    private Node buildHistoryTab() {
        VBox root = new VBox(18);
        root.setStyle("-fx-background-color:#07071a;-fx-padding:28;");
        root.getChildren().add(sectionTitle("BOOKING HISTORY"));

        VBox card = new VBox(14);
        card.setStyle(darkCard());
        VBox.setVgrow(card, Priority.ALWAYS);
        card.getChildren().add(sectionTitle("ALL CHECKOUTS"));

        TableView<BookingHistory> t = new TableView<>(bookingHistory);
        styleTable(t);

        TableColumn<BookingHistory,String> custCol = col("CUSTOMER",160);
        custCol.setCellValueFactory(d -> d.getValue().customerNameProperty());
        TableColumn<BookingHistory,Integer> rmCol = col("ROOM",80);
        rmCol.setCellValueFactory(d -> d.getValue().roomNumberProperty().asObject());
        TableColumn<BookingHistory,String> ciCol = col("CHECK-IN",160);
        ciCol.setCellValueFactory(d -> d.getValue().checkInProperty());
        TableColumn<BookingHistory,String> coCol = col("CHECK-OUT",160);
        coCol.setCellValueFactory(d -> d.getValue().checkOutProperty());
        TableColumn<BookingHistory,Double> amtCol = col("TOTAL (₹)",120);
        amtCol.setCellValueFactory(d -> d.getValue().totalAmountProperty().asObject());
        amtCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v,empty);
                if (empty||v==null){setText(null);return;}
                setText("₹"+fmt(v));
                setStyle("-fx-text-fill:#00d4ff;-fx-font-family:'Courier New';-fx-font-weight:bold;");
            }
        });

        t.getColumns().addAll(custCol, rmCol, ciCol, coCol, amtCol);
        VBox.setVgrow(t, Priority.ALWAYS);
        card.getChildren().add(t);

        // Revenue summary
        double totalRev = bookingHistory.stream().mapToDouble(BookingHistory::getTotalAmount).sum();
        Label revLbl = new Label("TOTAL REVENUE:   ₹" + fmt(totalRev));
        revLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 16));
        revLbl.setStyle("-fx-text-fill:#00d4ff;");
        card.getChildren().add(revLbl);

        root.getChildren().add(card);
        return scrollWrap(root);
    }

    // ══════════════════════════════════════════════
    //  FLOOR MAP TAB
    // ══════════════════════════════════════════════
    private Node buildFloorMapTab() {
        VBox root = new VBox(18);
        root.setStyle("-fx-background-color:#07071a;-fx-padding:28;");
        root.getChildren().add(sectionTitle("INTERACTIVE FLOOR MAP"));

        // Legend
        HBox legend = new HBox(22);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.getChildren().addAll(
                legendItem("#10f28b","Available"),
                legendItem("#ff4757","Occupied"),
                legendItem("#ffb800","Maintenance"),
                legendItem("#a855f7","VIP")
        );

        VBox infoPanel = new VBox(10);
        infoPanel.setStyle(
                "-fx-background-color:rgba(108,99,255,0.07);" +
                        "-fx-border-color:rgba(108,99,255,0.28);" +
                        "-fx-border-width:1;-fx-border-radius:12;-fx-background-radius:12;-fx-padding:18;" +
                        "-fx-min-width:210;"
        );
        Label infoTitle = new Label("SELECT A ROOM");
        infoTitle.setFont(Font.font("Courier New", FontWeight.BOLD, 12));
        infoTitle.setStyle("-fx-text-fill:white;-fx-letter-spacing:2;");
        Label infoBody = new Label("Click a tile\nto see details.");
        infoBody.setFont(Font.font("Courier New", 11));
        infoBody.setStyle("-fx-text-fill:rgba(255,255,255,0.4);");
        infoPanel.getChildren().addAll(infoTitle, infoBody);

        FlowPane tilesPane = new FlowPane(10, 10);
        tilesPane.setPrefWrapLength(700);

        Runnable buildMap = () -> {
            tilesPane.getChildren().clear();
            for (Room r : rooms) {
                VBox tile = buildRoomTile(r, infoTitle, infoBody);
                tilesPane.getChildren().add(tile);
            }
        };

        buildMap.run();

        Button refreshBtn = ghostBtn("🔄  Refresh Map");
        refreshBtn.setOnAction(e -> buildMap.run());

        HBox mainRow = new HBox(16);
        HBox.setHgrow(tilesPane, Priority.ALWAYS);
        ScrollPane tileScroll = new ScrollPane(tilesPane);
        tileScroll.setStyle("-fx-background-color:transparent;-fx-background:transparent;-fx-border-color:transparent;");
        tileScroll.setFitToWidth(true);
        HBox.setHgrow(tileScroll, Priority.ALWAYS);
        mainRow.getChildren().addAll(tileScroll, infoPanel);

        root.getChildren().addAll(legend, refreshBtn, mainRow);
        return scrollWrap(root);
    }

    private VBox buildRoomTile(Room r, Label infoTitle, Label infoBody) {
        String color = switch (r.getStatus()) {
            case "Available"   -> "#10f28b";
            case "Occupied"    -> "VIP".equals(r.getType()) ? "#a855f7" : "#ff4757";
            case "Maintenance" -> "#ffb800";
            default -> "#888";
        };

        VBox tile = new VBox(4);
        tile.setAlignment(Pos.CENTER);
        tile.setPrefWidth(95);
        tile.setPrefHeight(78);
        tile.setStyle(
                "-fx-background-color:"+color+"1a;" +
                        "-fx-border-color:"+color+";" +
                        "-fx-border-width:1.5;" +
                        "-fx-border-radius:10;-fx-background-radius:10;" +
                        "-fx-cursor:hand;"
        );

        Label numLbl = new Label(String.valueOf(r.getRoomNumber()));
        numLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 15));
        numLbl.setStyle("-fx-text-fill:white;");

        Label typeLbl = new Label(r.getType().toUpperCase());
        typeLbl.setFont(Font.font("Courier New", 8));
        typeLbl.setStyle("-fx-text-fill:rgba(255,255,255,0.55);-fx-letter-spacing:1;");

        Label statLbl = new Label(r.getStatus());
        statLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        statLbl.setStyle("-fx-text-fill:"+color+";");

        tile.getChildren().addAll(numLbl, typeLbl, statLbl);

        tile.setOnMouseEntered(e -> tile.setStyle(
                "-fx-background-color:"+color+"33;" +
                        "-fx-border-color:"+color+";" +
                        "-fx-border-width:1.5;" +
                        "-fx-border-radius:10;-fx-background-radius:10;" +
                        "-fx-scale-x:1.05;-fx-scale-y:1.05;-fx-cursor:hand;" +
                        "-fx-effect:dropshadow(gaussian,"+color+",14,0,0,0);"
        ));
        tile.setOnMouseExited(e -> tile.setStyle(
                "-fx-background-color:"+color+"1a;" +
                        "-fx-border-color:"+color+";" +
                        "-fx-border-width:1.5;" +
                        "-fx-border-radius:10;-fx-background-radius:10;-fx-cursor:hand;"
        ));

        tile.setOnMouseClicked(e -> {
            infoTitle.setText("ROOM  " + r.getRoomNumber());
            String guest = activeBookings.stream()
                    .filter(b -> b.getRoom()==r)
                    .map(b -> b.getCustomer().getName() + "\n" + b.getCustomer().getPhone() +
                            "\nIn: " + b.getCheckInTime().format(DateTimeFormatter.ofPattern("dd MMM HH:mm")))
                    .findFirst().orElse("—");
            infoBody.setText(
                    "Type:   " + r.getType() + "\n" +
                            "Price:  ₹" + String.format("%.0f",r.getPrice()) + "/night\n" +
                            "Status: " + r.getStatus() + "\n" +
                            "Guest:  " + guest
            );
            infoBody.setStyle("-fx-text-fill:rgba(255,255,255,0.75);-fx-font-family:'Courier New';-fx-font-size:12;");
        });

        return tile;
    }

    // ══════════════════════════════════════════════
    //  MAINTENANCE TAB
    // ══════════════════════════════════════════════
    private Node buildMaintenanceTab() {
        VBox root = new VBox(18);
        root.setStyle("-fx-background-color:#07071a;-fx-padding:28;");
        root.getChildren().add(sectionTitle("MAINTENANCE SYSTEM"));

        // Stats
        HBox stats = new HBox(14);
        long pending = maintenanceLogs.size();
        long maintRooms = rooms.stream().filter(r -> "Maintenance".equals(r.getStatus())).count();
        stats.getChildren().addAll(
                miniStat("PENDING TICKETS", String.valueOf(pending), "#ffb800"),
                miniStat("ROOMS IN MAINT.",  String.valueOf(maintRooms), "#ff4757"),
                miniStat("TOTAL ROOMS",      String.valueOf(rooms.size()), "#6c63ff")
        );

        // Form card
        VBox formCard = new VBox(14);
        formCard.setStyle(darkCard());
        formCard.getChildren().add(sectionTitle("LOG MAINTENANCE ISSUE"));

        HBox row = new HBox(12);
        ComboBox<Room> roomBox = new ComboBox<>(rooms);
        roomBox.setPromptText("Select Room");
        roomBox.setMaxWidth(200);
        styleCombo(roomBox);
        roomBox.setButtonCell(roomCell()); roomBox.setCellFactory(lv -> roomCell());

        TextField issueF = darkField("Issue Description");
        HBox.setHgrow(issueF, Priority.ALWAYS);

        Button logBtn = primaryBtn("⚡  LOG ISSUE");
        Label msg = msgLabel("");

        logBtn.setOnAction(e -> {
            Room sel = roomBox.getValue();
            if (sel==null) { setMsg(msg,"⚠ Select a room",false); return; }
            if ("Occupied".equals(sel.getStatus())) { setMsg(msg,"⚠ Room is occupied",false); return; }
            String issue = issueF.getText().isBlank() ? "General maintenance" : issueF.getText().trim();
            sel.setStatus("Maintenance");
            maintenanceLogs.add(new MaintenanceLog(sel.getRoomNumber(), issue, LocalDate.now().toString()));
            setMsg(msg,"✓ Logged for Room "+sel.getRoomNumber(),true);
            issueF.clear(); roomBox.setValue(null);
        });

        row.getChildren().addAll(roomBox, issueF, logBtn);
        formCard.getChildren().addAll(row, msg);

        // Log table
        VBox tableCard = new VBox(14);
        tableCard.setStyle(darkCard());
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        tableCard.getChildren().add(sectionTitle("MAINTENANCE LOG"));

        TableView<MaintenanceLog> table = new TableView<>(maintenanceLogs);
        styleTable(table);

        TableColumn<MaintenanceLog,Integer> rmCol = col("ROOM #",80);
        rmCol.setCellValueFactory(d -> d.getValue().roomNumberProperty().asObject());

        TableColumn<MaintenanceLog,String> issueCol = col("ISSUE",300);
        issueCol.setCellValueFactory(d -> d.getValue().issueProperty());

        TableColumn<MaintenanceLog,String> dateCol = col("DATE",130);
        dateCol.setCellValueFactory(d -> d.getValue().dateProperty());

        table.getColumns().addAll(rmCol, issueCol, dateCol);
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setPrefHeight(280);

        Button resolveBtn = primaryBtn("✓  MARK RESOLVED");
        resolveBtn.setOnAction(e -> {
            MaintenanceLog sel = table.getSelectionModel().getSelectedItem();
            if (sel==null) return;
            rooms.stream().filter(r -> r.getRoomNumber()==sel.getRoomNumber())
                    .findFirst().ifPresent(r -> r.setStatus("Available"));
            maintenanceLogs.remove(sel);
        });

        tableCard.getChildren().addAll(table, resolveBtn);
        root.getChildren().addAll(stats, formCard, tableCard);
        return scrollWrap(root);
    }

    // ══════════════════════════════════════════════
    //  UTILITIES & HELPERS
    // ══════════════════════════════════════════════

    private void seedData() {
        rooms.addAll(
                new Room(101,"Standard",1200,"Available"),
                new Room(102,"Standard",1200,"Available"),
                new Room(103,"Deluxe",  2800,"Available"),
                new Room(104,"Deluxe",  2800,"Occupied"),
                new Room(105,"Suite",   5500,"Available"),
                new Room(201,"Standard",1400,"Maintenance"),
                new Room(202,"Suite",   6000,"Available"),
                new Room(203,"VIP",    12000,"Available"),
                new Room(301,"VIP",    15000,"Occupied"),
                new Room(302,"Deluxe", 3200,"Available")
        );
        customers.addAll(
                new Customer(customerIdCounter.getAndIncrement(),"Arjun Sharma","9876543210","arjun@mail.com"),
                new Customer(customerIdCounter.getAndIncrement(),"Priya Nair","8765432109","priya@mail.com"),
                new Customer(customerIdCounter.getAndIncrement(),"James Wilson","7654321098","james@mail.com")
        );
    }

    private void setActive(Button[] all, Button active) {
        for (Button b : all) applyNavStyle(b, false);
        applyNavStyle(active, true);
        active.setOnMouseEntered(null);
        active.setOnMouseExited(null);
    }

    private Button navBtn(String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setFont(Font.font("Courier New", 12));
        applyNavStyle(b, false);
        return b;
    }

    private void applyNavStyle(Button b, boolean active) {
        if (active) {
            b.setStyle(
                    "-fx-background-color:rgba(108,99,255,0.18);" +
                            "-fx-border-color:rgba(108,99,255,0.6);" +
                            "-fx-border-width:0 0 0 3;" +
                            "-fx-text-fill:#6c63ff;" +
                            "-fx-padding:10 12 10 10;" +
                            "-fx-background-radius:0 8 8 0;" +
                            "-fx-font-weight:bold;-fx-cursor:hand;"
            );
        } else {
            b.setStyle(
                    "-fx-background-color:transparent;" +
                            "-fx-border-color:transparent;" +
                            "-fx-border-width:0 0 0 3;" +
                            "-fx-text-fill:rgba(255,255,255,0.5);" +
                            "-fx-padding:10 12 10 10;" +
                            "-fx-background-radius:8;-fx-cursor:hand;"
            );
            b.setOnMouseEntered(e -> b.setStyle(
                    "-fx-background-color:rgba(255,255,255,0.04);" +
                            "-fx-border-color:transparent;-fx-border-width:0 0 0 3;" +
                            "-fx-text-fill:white;-fx-padding:10 12 10 10;" +
                            "-fx-background-radius:8;-fx-cursor:hand;"
            ));
            b.setOnMouseExited(e -> applyNavStyle(b, false));
        }
    }

    private Label sideSection(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        l.setStyle("-fx-text-fill:rgba(255,255,255,0.2);-fx-letter-spacing:2;-fx-padding:12 4 4 4;");
        return l;
    }

    private Label sectionTitle(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Courier New", FontWeight.BOLD, 14));
        l.setStyle("-fx-text-fill:white;-fx-letter-spacing:2;");
        return l;
    }

    private Label mutedLabel(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Courier New", 11));
        l.setStyle("-fx-text-fill:rgba(255,255,255,0.4);");
        return l;
    }

    private Label fieldLabel(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        l.setStyle("-fx-text-fill:rgba(255,255,255,0.3);-fx-letter-spacing:2;-fx-padding:0 0 4 0;");
        return l;
    }

    private TextField loginField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(loginFieldStyle());
        return tf;
    }

    private String loginFieldStyle() {
        return "-fx-background-color:rgba(255,255,255,0.05);" +
                "-fx-border-color:rgba(108,99,255,0.38);" +
                "-fx-border-width:1;-fx-border-radius:8;-fx-background-radius:8;" +
                "-fx-text-fill:white;-fx-prompt-text-fill:rgba(255,255,255,0.2);" +
                "-fx-font-family:'Courier New';-fx-padding:13 15;";
    }

    private TextField darkField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
                "-fx-background-color:rgba(255,255,255,0.05);" +
                        "-fx-border-color:rgba(108,99,255,0.3);" +
                        "-fx-border-width:1;-fx-border-radius:8;-fx-background-radius:8;" +
                        "-fx-text-fill:white;-fx-prompt-text-fill:rgba(255,255,255,0.18);" +
                        "-fx-font-family:'Courier New';-fx-padding:10 13;"
        );
        return tf;
    }

    private ComboBox<String> darkCombo(String... items) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(items);
        if (items.length>0) cb.setValue(items[0]);
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle(
                "-fx-background-color:rgba(255,255,255,0.05);" +
                        "-fx-border-color:rgba(108,99,255,0.3);" +
                        "-fx-border-width:1;-fx-border-radius:8;-fx-background-radius:8;" +
                        "-fx-font-family:'Courier New';"
        );
        return cb;
    }

    private <T> void styleCombo(ComboBox<T> cb) {
        cb.setStyle(
                "-fx-background-color:rgba(255,255,255,0.05);" +
                        "-fx-border-color:rgba(108,99,255,0.3);" +
                        "-fx-border-width:1;-fx-border-radius:8;-fx-background-radius:8;" +
                        "-fx-font-family:'Courier New';"
        );
    }

    private Button primaryBtn(String text) {
        Button b = new Button(text);
        b.setFont(Font.font("Courier New", FontWeight.BOLD, 11));
        b.setStyle(
                "-fx-background-color:linear-gradient(to right,#6c63ff,#00d4ff);" +
                        "-fx-text-fill:white;-fx-border-color:transparent;" +
                        "-fx-background-radius:8;-fx-border-radius:8;-fx-padding:10 20;-fx-cursor:hand;"
        );
        b.setOnMouseEntered(e -> b.setStyle(
                "-fx-background-color:linear-gradient(to right,#7c73ff,#20e4ff);" +
                        "-fx-text-fill:white;-fx-border-color:transparent;" +
                        "-fx-background-radius:8;-fx-border-radius:8;-fx-padding:10 20;-fx-cursor:hand;" +
                        "-fx-effect:dropshadow(gaussian,rgba(108,99,255,0.6),14,0,0,0);"
        ));
        b.setOnMouseExited(e -> b.setStyle(
                "-fx-background-color:linear-gradient(to right,#6c63ff,#00d4ff);" +
                        "-fx-text-fill:white;-fx-border-color:transparent;" +
                        "-fx-background-radius:8;-fx-border-radius:8;-fx-padding:10 20;-fx-cursor:hand;"
        ));
        return b;
    }

    private Button ghostBtn(String text) {
        Button b = new Button(text);
        b.setFont(Font.font("Courier New", FontWeight.BOLD, 11));
        b.setStyle("-fx-background-color:transparent;-fx-border-color:rgba(108,99,255,0.4);-fx-border-width:1;-fx-border-radius:8;-fx-text-fill:rgba(255,255,255,0.65);-fx-padding:9 18;-fx-cursor:hand;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color:rgba(108,99,255,0.15);-fx-border-color:#6c63ff;-fx-border-width:1;-fx-border-radius:8;-fx-text-fill:white;-fx-padding:9 18;-fx-cursor:hand;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color:transparent;-fx-border-color:rgba(108,99,255,0.4);-fx-border-width:1;-fx-border-radius:8;-fx-text-fill:rgba(255,255,255,0.65);-fx-padding:9 18;-fx-cursor:hand;"));
        return b;
    }

    private Button dangerBtn(String text) {
        Button b = new Button(text);
        b.setFont(Font.font("Courier New", FontWeight.BOLD, 11));
        b.setStyle("-fx-background-color:rgba(255,71,87,0.15);-fx-border-color:#c0392b;-fx-border-width:1;-fx-border-radius:8;-fx-text-fill:#ff6b6b;-fx-padding:9 18;-fx-cursor:hand;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color:rgba(255,71,87,0.3);-fx-border-color:#ff4757;-fx-border-width:1;-fx-border-radius:8;-fx-text-fill:white;-fx-padding:9 18;-fx-cursor:hand;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color:rgba(255,71,87,0.15);-fx-border-color:#c0392b;-fx-border-width:1;-fx-border-radius:8;-fx-text-fill:#ff6b6b;-fx-padding:9 18;-fx-cursor:hand;"));
        return b;
    }

    private Label msgLabel(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Courier New", 11));
        return l;
    }

    private void setMsg(Label l, String text, boolean ok) {
        l.setText(text);
        l.setStyle("-fx-text-fill:" + (ok ? "#10f28b" : "#ff4757") + ";-fx-font-family:'Courier New';-fx-font-size:11;");
    }

    private <T> void styleTable(TableView<T> t) {
        t.setStyle(
                "-fx-background-color:rgba(255,255,255,0.02);" +
                        "-fx-border-color:rgba(108,99,255,0.2);" +
                        "-fx-border-radius:10;-fx-background-radius:10;" +
                        "-fx-font-family:'Courier New';-fx-font-size:12;"
        );
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private <S,T> TableColumn<S,T> col(String title, int prefW) {
        TableColumn<S,T> c = new TableColumn<>(title);
        c.setPrefWidth(prefW);
        return c;
    }

    private String darkCard() {
        return "-fx-background-color:rgba(255,255,255,0.035);" +
                "-fx-border-color:rgba(108,99,255,0.22);" +
                "-fx-border-width:1;" +
                "-fx-border-radius:14;-fx-background-radius:14;" +
                "-fx-padding:20;";
    }

    private ScrollPane scrollWrap(Node n) {
        ScrollPane sp = new ScrollPane(n);
        sp.setStyle("-fx-background-color:#07071a;-fx-background:#07071a;-fx-border-color:transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return sp;
    }

    // Invoice helpers
    private VBox invRow(String label, String value) {
        VBox v = new VBox(2);
        Label l = new Label(label);
        l.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        l.setStyle("-fx-text-fill:rgba(255,255,255,0.28);-fx-letter-spacing:2;");
        Label val = new Label(value);
        val.setFont(Font.font("Courier New", 13));
        val.setStyle("-fx-text-fill:white;");
        v.getChildren().addAll(l, val);
        return v;
    }

    private HBox invHeader() {
        HBox row = new HBox();
        row.setStyle("-fx-background-color:rgba(108,99,255,0.08);-fx-padding:7 12;-fx-background-radius:5;");
        Label d = new Label("DESCRIPTION");
        d.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        d.setStyle("-fx-text-fill:rgba(255,255,255,0.35);-fx-letter-spacing:2;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label a = new Label("AMOUNT (₹)");
        a.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        a.setStyle("-fx-text-fill:rgba(255,255,255,0.35);-fx-letter-spacing:2;");
        row.getChildren().addAll(d, sp, a);
        return row;
    }

    private HBox invItem(String desc, double amount) {
        HBox row = new HBox();
        row.setStyle("-fx-padding:8 12;-fx-border-color:rgba(255,255,255,0.04);-fx-border-width:0 0 1 0;");
        Label d = new Label(desc);
        d.setFont(Font.font("Courier New", 12));
        d.setStyle("-fx-text-fill:rgba(255,255,255,0.75);");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label a = new Label(fmt(amount));
        a.setFont(Font.font("Courier New", 12));
        a.setStyle("-fx-text-fill:white;");
        row.getChildren().addAll(d, sp, a);
        return row;
    }

    private HBox totalRow(String label, String value, boolean grand) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_RIGHT);
        Label l = new Label(label + "  ");
        l.setFont(Font.font("Courier New", grand?FontWeight.BOLD:FontWeight.NORMAL, grand?14:12));
        l.setStyle("-fx-text-fill:" + (grand?"white":"rgba(255,255,255,0.5)") + ";");
        Label v = new Label(value);
        v.setFont(Font.font("Courier New", grand?FontWeight.BOLD:FontWeight.NORMAL, grand?14:12));
        v.setStyle("-fx-text-fill:" + (grand?"#00d4ff":"rgba(255,255,255,0.8)") + ";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        row.getChildren().addAll(sp, l, v);
        return row;
    }

    private Separator invSep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color:rgba(108,99,255,0.2);");
        VBox.setMargin(s, new Insets(6, 40, 6, 40));
        return s;
    }

    private HBox legendItem(String color, String label) {
        HBox item = new HBox(8);
        item.setAlignment(Pos.CENTER_LEFT);
        Rectangle dot = new Rectangle(12, 12);
        dot.setFill(Color.web(color));
        dot.setArcWidth(4); dot.setArcHeight(4);
        Label l = new Label(label);
        l.setFont(Font.font("Courier New", 11));
        l.setStyle("-fx-text-fill:rgba(255,255,255,0.5);");
        item.getChildren().addAll(dot, l);
        return item;
    }

    private VBox miniStat(String label, String val, String color) {
        VBox c = new VBox(4);
        c.setAlignment(Pos.CENTER);
        c.setStyle("-fx-background-color:"+color+"18;-fx-border-color:"+color+"44;-fx-border-width:1;-fx-border-radius:10;-fx-background-radius:10;-fx-padding:16 24;");
        HBox.setHgrow(c, Priority.ALWAYS);
        Label v = new Label(val);
        v.setFont(Font.font("Courier New", FontWeight.BOLD, 28));
        v.setStyle("-fx-text-fill:"+color+";");
        Label l = new Label(label);
        l.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        l.setStyle("-fx-text-fill:rgba(255,255,255,0.38);-fx-letter-spacing:2;");
        c.getChildren().addAll(v, l);
        return c;
    }

    private ListCell<Customer> customerCell() {
        return new ListCell<>() {
            @Override protected void updateItem(Customer c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty||c==null ? null : "#"+c.getId()+"  "+c.getName());
                setStyle("-fx-font-family:'Courier New';-fx-text-fill:white;-fx-background-color:transparent;");
            }
        };
    }

    private ListCell<Room> roomCell() {
        return new ListCell<>() {
            @Override protected void updateItem(Room r, boolean empty) {
                super.updateItem(r, empty);
                setText(empty||r==null ? null : "Room "+r.getRoomNumber()+"  ("+r.getType()+")  —  "+r.getStatus());
                setStyle("-fx-font-family:'Courier New';-fx-text-fill:white;-fx-background-color:transparent;");
            }
        };
    }

    private void showAlert(String msg, boolean isInfo) {
        Alert a = new Alert(isInfo ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING);
        a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    private void confirmDialog(String msg, Runnable onYes) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait().filter(r -> r==ButtonType.OK).ifPresent(r -> onYes.run());
    }

    private String fmt(double v) { return String.format("%.2f", v); }
    private String fmtShort(double v) {
        if (v>=100000) return String.format("%.1fL", v/100000);
        if (v>=1000)   return String.format("%.1fK", v/1000);
        return String.format("%.0f", v);
    }
    private String now() { return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")); }

    public static void main(String[] args) { launch(args); }
}

