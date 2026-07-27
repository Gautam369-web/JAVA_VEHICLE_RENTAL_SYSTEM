package com.vehiclerental.ui;

import com.vehiclerental.model.vehicle.*;
import com.vehiclerental.model.rental.*;
import com.vehiclerental.service.*;
import com.vehiclerental.persistence.*;
import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.stream.*;

public class VehicleRentalApp extends Application {

    private VehicleRentalService service;
    private JsonPersistenceService persistenceService;
    private Stage primaryStage;
    private Scene mainScene;

    // UI Components
    private TabPane mainTabPane;
    private TableView<Vehicle> vehicleTable;
    private TableView<Rental> rentalTable;
    private TableView<Customer> customerTable;
    private ObservableList<Vehicle> vehicleList;
    private ObservableList<Rental> rentalList;
    private ObservableList<Customer> customerList;

    // Header stat labels
    private Label totalVehiclesLabel, availableVehiclesLabel, activeRentalsLabel, totalRevenueLabel;
    private Label totalCustomersLabel, overdueRentalsLabel;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.service = new VehicleRentalService();
        this.persistenceService = new JsonPersistenceService(service);

        // Load persisted data if available; otherwise generate sample data
        persistenceService.loadAll();
        if (service.getAllVehicles().isEmpty()) {
            initializeSampleData();
            persistenceService.saveAll();
        }

        primaryStage.setTitle("Vehicle Rental Management System");
        primaryStage.setMinWidth(1240);
        primaryStage.setMinHeight(820);

        createMainUI();
        primaryStage.setScene(mainScene);
        primaryStage.show();

        // Populate table data
        refreshAllData();
    }

    private void initializeSampleData() {
        service.addVehicle(new Sedan("Toyota", "Camry", 2023, "ABC1234", 55.0, "Silver", 15000, "GASOLINE",
                4, "SEDAN", "AUTOMATIC", true, true));
        service.addVehicle(new SUV("Toyota", "RAV4", 2023, "BCD7890", 100.0, "Green", 18000, "HYBRID",
                "COMPACT", false, false, true, 1500));
        service.addVehicle(new Van("Mercedes", "Sprinter", 2023, "MNO7890", 180.0, "White", 25000, "DIESEL",
                319, 3, true, true, "CARGO"));
        service.addVehicle(new SUV("Tesla", "Model Y", 2024, "JKL3456", 150.0, "Red", 5000, "ELECTRIC",
                "MID_SIZE", true, false, false, 3500));
        service.addVehicle(new Sedan("Honda", "Accord", 2024, "DEF5678", 90.0, "White", 8000, "HYBRID",
                4, "SEDAN", "CVT", true, true));
        service.addVehicle(new Sedan("BMW", "3 Series", 2024, "YZA3456", 110.0, "Gray", 3000, "GASOLINE",
                4, "SEDAN", "AUTOMATIC", true, true));
        service.addVehicle(new Van("Honda", "Odyssey", 2024, "PQR1234", 130.0, "Blue", 12000, "GASOLINE",
                150, 8, true, true, "PASSENGER"));
        service.addVehicle(new Motorcycle("Harley-Davidson", "Street Glide", 2023, "STU5678", 85.0, "Black", 8000, "GASOLINE",
                1868, "TOURING", true, false));
        service.addVehicle(new SUV("Ford", "Explorer", 2023, "GHI9012", 120.0, "Black", 20000, "GASOLINE",
                "MID_SIZE", true, true, true, 5000));
        service.addVehicle(new Motorcycle("Honda", "CBR600RR", 2024, "VWX9012", 75.0, "Red", 3000, "GASOLINE",
                599, "SPORT", true, false));

        service.addCustomer(new Customer("C001", "John Smith", "john@email.com", "555-1234", "DL123456"));
        service.addCustomer(new Customer("C002", "Jane Doe", "jane@email.com", "555-5678", "DL789012"));
        service.addCustomer(new Customer("C003", "Bob Wilson", "bob@email.com", "555-9012", "DL345678"));
    }

    private void createMainUI() {
        mainTabPane = new TabPane();
        mainTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab dashboardTab = new Tab("📊  Dashboard");
        dashboardTab.setContent(createDashboardTab());
        dashboardTab.setClosable(false);

        Tab vehiclesTab = new Tab("🚗  Vehicles");
        vehiclesTab.setContent(createVehiclesTabContent());
        vehiclesTab.setClosable(false);

        Tab rentalsTab = new Tab("📋  Rentals");
        rentalsTab.setContent(createRentalsTabContent());
        rentalsTab.setClosable(false);

        Tab customersTab = new Tab("👥  Customers");
        customersTab.setContent(createCustomersTabContent());
        customersTab.setClosable(false);

        Tab reportsTab = new Tab("📈  Reports");
        reportsTab.setContent(createReportsTabContent());
        reportsTab.setClosable(false);

        mainTabPane.getTabs().addAll(dashboardTab, vehiclesTab, rentalsTab, customersTab, reportsTab);

        BorderPane root = new BorderPane();
        root.setCenter(mainTabPane);
        root.setTop(createHeader());

        mainScene = new Scene(root, 1300, 850);
        mainScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
    }

    private Node createHeader() {
        HBox header = new HBox(20);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("🚗  Vehicle Rental Management System");
        title.getStyleClass().add("header-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox statsBox = new HBox(10);
        statsBox.setAlignment(Pos.CENTER_RIGHT);

        totalVehiclesLabel = createHeaderChip("Total: " + service.getAllVehicles().size(), "#58a6ff");
        availableVehiclesLabel = createHeaderChip("Available: " + service.getAvailableVehicles().size(), "#3fb950");
        activeRentalsLabel = createHeaderChip("Active: " + service.getActiveRentals().size(), "#d29922");
        totalRevenueLabel = createHeaderChip("Revenue: $" + String.format("%,.2f", service.getTotalRevenue()), "#a371f7");
        totalCustomersLabel = createHeaderChip("Customers: " + service.getAllCustomers().size(), "#38d9a9");
        overdueRentalsLabel = createHeaderChip("Overdue: " + service.getOverdueRentals().size(), "#f85149");

        statsBox.getChildren().addAll(totalVehiclesLabel, availableVehiclesLabel, activeRentalsLabel, totalRevenueLabel, totalCustomersLabel, overdueRentalsLabel);

        header.getChildren().addAll(title, spacer, statsBox);
        return header;
    }

    private Label createHeaderChip(String text, String colorHex) {
        Label label = new Label(text);
        label.getStyleClass().add("header-chip");
        label.setStyle("-fx-border-color: " + colorHex + "; -fx-text-fill: #ffffff;");
        return label;
    }

    private Node createDashboardTab() {
        VBox dashboard = new VBox(24);
        dashboard.setPadding(new Insets(24));
        dashboard.setStyle("-fx-background-color: #0d1117;");

        // Stats Row
        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        VBox stat1 = createStatCard("TOTAL VEHICLES", String.valueOf(service.getAllVehicles().size()), "#58a6ff");
        VBox stat2 = createStatCard("AVAILABLE FLEET", String.valueOf(service.getAvailableVehicles().size()), "#3fb950");
        VBox stat3 = createStatCard("ACTIVE RENTALS", String.valueOf(service.getActiveRentals().size()), "#d29922");
        VBox stat4 = createStatCard("TOTAL REVENUE", "$" + String.format("%,.2f", service.getTotalRevenue()), "#a371f7");
        VBox stat5 = createStatCard("REGISTERED CUSTOMERS", String.valueOf(service.getAllCustomers().size()), "#38d9a9");
        VBox stat6 = createStatCard("OVERDUE RENTALS", String.valueOf(service.getOverdueRentals().size()), "#f85149");

        statsRow.getChildren().addAll(stat1, stat2, stat3, stat4, stat5, stat6);

        // Charts Row
        HBox chartsRow = new HBox(20);
        chartsRow.setAlignment(Pos.CENTER);

        VBox revenueChartBox = createChartBox("Revenue by Vehicle Type ($)", createRevenueChart());
        revenueChartBox.setPrefWidth(620);

        VBox vehicleTypeChartBox = createChartBox("Fleet Distribution by Type", createVehicleTypeChart());
        vehicleTypeChartBox.setPrefWidth(480);

        chartsRow.getChildren().addAll(revenueChartBox, vehicleTypeChartBox);

        // Activity Log Box
        VBox activityBox = createRecentActivityBox();

        dashboard.getChildren().addAll(statsRow, chartsRow, activityBox);
        return new ScrollPane(dashboard);
    }

    private VBox createStatCard(String title, String value, String accentColor) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPrefWidth(185);
        card.setStyle("-fx-border-color: #30363d; -fx-border-width: 1px 1px 1px 4px; -fx-border-color: #30363d #30363d #30363d " + accentColor + ";");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private VBox createChartBox(String title, Node chart) {
        VBox box = new VBox(12);
        box.getStyleClass().add("panel-card");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("panel-title");

        box.getChildren().addAll(titleLabel, chart);
        VBox.setVgrow(chart, Priority.ALWAYS);
        return box;
    }

    private BarChart<String, Number> createRevenueChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Vehicle Type");
        yAxis.setLabel("Revenue ($)");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(true);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Map<String, Double> revenueByType = service.getRevenueByVehicleType();

        for (Map.Entry<String, Double> entry : revenueByType.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        chart.getData().add(series);
        return chart;
    }

    private PieChart createVehicleTypeChart() {
        PieChart chart = new PieChart();
        chart.setLegendVisible(true);
        chart.setAnimated(true);

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        Map<String, Long> typeCounts = service.getVehicleCountByType();

        for (Map.Entry<String, Long> entry : typeCounts.entrySet()) {
            data.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        if (data.isEmpty()) {
            data.add(new PieChart.Data("No Data", 1));
        }

        chart.setData(data);
        return chart;
    }

    private void refreshAllData() {
        vehicleList.setAll(service.getAllVehicles());
        rentalList.setAll(service.getAllRentals());
        customerList.setAll(service.getAllCustomers());

        updateDashboardStats();
    }

    private void updateDashboardStats() {
        totalVehiclesLabel.setText("Total: " + service.getAllVehicles().size());
        availableVehiclesLabel.setText("Available: " + service.getAvailableVehicles().size());
        activeRentalsLabel.setText("Active: " + service.getActiveRentals().size());
        totalRevenueLabel.setText("Revenue: $" + String.format("%,.2f", service.getTotalRevenue()));
        totalCustomersLabel.setText("Customers: " + service.getAllCustomers().size());
        overdueRentalsLabel.setText("Overdue: " + service.getOverdueRentals().size());
    }

    private VBox createVehiclesTabContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #0d1117;");

        HBox toolbar = new HBox(14);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search brand, model, plate, or ID...");
        searchField.setPrefWidth(300);

        ComboBox<String> typeFilter = new ComboBox<>(FXCollections.observableArrayList("All Types", "Sedan", "SUV", "Van", "Motorcycle"));
        typeFilter.setValue("All Types");
        typeFilter.setPrefWidth(140);

        Runnable applyFilter = () -> {
            String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
            String selectedType = typeFilter.getValue();
            List<Vehicle> filtered = service.getAllVehicles().stream()
                .filter(v -> {
                    boolean typeMatch = selectedType == null || "All Types".equalsIgnoreCase(selectedType) ||
                            v.getVehicleType().getDisplayName().equalsIgnoreCase(selectedType);
                    boolean searchMatch = query.isEmpty() ||
                            v.getBrand().toLowerCase().contains(query) ||
                            v.getModel().toLowerCase().contains(query) ||
                            v.getLicensePlate().toLowerCase().contains(query) ||
                            v.getId().toLowerCase().contains(query);
                    return typeMatch && searchMatch;
                })
                .collect(Collectors.toList());
            vehicleList.setAll(filtered);
        };

        searchField.textProperty().addListener((obs, o, n) -> applyFilter.run());
        typeFilter.valueProperty().addListener((obs, o, n) -> applyFilter.run());

        Button addBtn = new Button("➕ Add Vehicle");
        addBtn.getStyleClass().add("primary-button");
        addBtn.setOnAction(e -> showAddVehicleDialog());

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> refreshAllData());

        toolbar.getChildren().addAll(searchField, typeFilter, addBtn, refreshBtn);

        vehicleTable = new TableView<>();
        vehicleList = FXCollections.observableArrayList();
        vehicleTable.setItems(vehicleList);
        vehicleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Vehicle, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(80);

        TableColumn<Vehicle, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleType().getDisplayName()));
        typeCol.setPrefWidth(90);

        TableColumn<Vehicle, String> brandCol = new TableColumn<>("Brand");
        brandCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBrand()));
        brandCol.setPrefWidth(110);

        TableColumn<Vehicle, String> modelCol = new TableColumn<>("Model");
        modelCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModel()));
        modelCol.setPrefWidth(110);

        TableColumn<Vehicle, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getYear()).asObject());
        yearCol.setPrefWidth(70);

        TableColumn<Vehicle, String> plateCol = new TableColumn<>("License Plate");
        plateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLicensePlate()));
        plateCol.setPrefWidth(110);

        TableColumn<Vehicle, Double> rateCol = new TableColumn<>("Rate/Day");
        rateCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getBaseRatePerDay()).asObject());
        rateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText("$" + String.format("%,.2f", item));
                    setTextFill(Color.web("#58a6ff"));
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        rateCol.setPrefWidth(100);

        TableColumn<Vehicle, Boolean> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(c -> new SimpleBooleanProperty(c.getValue().isAvailable()));
        availCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText(item ? "AVAILABLE" : "RENTED");
                    setTextFill(item ? Color.web("#3fb950") : Color.web("#f85149"));
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        availCol.setPrefWidth(100);

        TableColumn<Vehicle, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));

        vehicleTable.getColumns().addAll(idCol, typeCol, brandCol, modelCol, yearCol, plateCol, rateCol, availCol, descCol);

        ContextMenu contextMenu = new ContextMenu();
        MenuItem editItem = new MenuItem("✏️ Edit Settings");
        editItem.setOnAction(e -> showEditVehicleDialog(vehicleTable.getSelectionModel().getSelectedItem()));

        MenuItem rentItem = new MenuItem("📋 Rent Vehicle");
        rentItem.setOnAction(e -> showRentVehicleDialog(vehicleTable.getSelectionModel().getSelectedItem()));

        MenuItem deleteItem = new MenuItem("🗑️ Delete Vehicle");
        deleteItem.setOnAction(e -> {
            Vehicle v = vehicleTable.getSelectionModel().getSelectedItem();
            if (v != null) {
                service.removeVehicle(v.getId());
                persistenceService.saveAll();
                refreshAllData();
            }
        });

        contextMenu.getItems().addAll(editItem, rentItem, new SeparatorMenuItem(), deleteItem);
        vehicleTable.setContextMenu(contextMenu);

        root.getChildren().addAll(toolbar, vehicleTable);
        VBox.setVgrow(vehicleTable, Priority.ALWAYS);

        return root;
    }

    private VBox createRentalsTabContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #0d1117;");

        HBox toolbar = new HBox(14);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search rental ID, customer, email...");
        searchField.setPrefWidth(300);

        ComboBox<Rental.RentalStatus> statusFilter = new ComboBox<>(FXCollections.observableArrayList(Rental.RentalStatus.values()));
        statusFilter.setPromptText("All Status");
        statusFilter.setPrefWidth(140);

        Runnable applyRentalFilter = () -> {
            String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
            Rental.RentalStatus status = statusFilter.getValue();
            List<Rental> filtered = service.getAllRentals().stream()
                .filter(r -> {
                    boolean statusMatch = status == null || r.getStatus() == status;
                    boolean searchMatch = query.isEmpty() ||
                            r.getRentalId().toLowerCase().contains(query) ||
                            r.getCustomerName().toLowerCase().contains(query) ||
                            r.getCustomerEmail().toLowerCase().contains(query);
                    return statusMatch && searchMatch;
                })
                .collect(Collectors.toList());
            rentalList.setAll(filtered);
        };

        searchField.textProperty().addListener((obs, o, n) -> applyRentalFilter.run());
        statusFilter.valueProperty().addListener((obs, o, n) -> applyRentalFilter.run());

        Button newRentalBtn = new Button("➕ New Rental");
        newRentalBtn.getStyleClass().add("primary-button");
        newRentalBtn.setOnAction(e -> showNewRentalDialog());

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> refreshAllData());

        toolbar.getChildren().addAll(searchField, statusFilter, newRentalBtn, refreshBtn);

        rentalTable = new TableView<>();
        rentalList = FXCollections.observableArrayList();
        rentalTable.setItems(rentalList);
        rentalTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Rental, String> idCol = new TableColumn<>("Rental ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRentalId().substring(0, 8)));
        idCol.setPrefWidth(100);

        TableColumn<Rental, String> vehicleCol = new TableColumn<>("Vehicle");
        vehicleCol.setCellValueFactory(c -> {
            Vehicle v = service.getVehicle(c.getValue().getVehicleId());
            return new SimpleStringProperty(v != null ? v.getBrand() + " " + v.getModel() : "Unknown");
        });
        vehicleCol.setPrefWidth(140);

        TableColumn<Rental, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));
        customerCol.setPrefWidth(140);

        TableColumn<Rental, LocalDate> startCol = new TableColumn<>("Start Date");
        startCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStartDate()));
        startCol.setCellFactory(col -> new TableCell<>() {
            private DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy");
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(fmt));
                setTextFill(Color.web("#ffffff"));
            }
        });
        startCol.setPrefWidth(110);

        TableColumn<Rental, LocalDate> endCol = new TableColumn<>("End Date");
        endCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEndDate()));
        endCol.setCellFactory(col -> new TableCell<>() {
            private DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy");
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(fmt));
                setTextFill(Color.web("#ffffff"));
            }
        });
        endCol.setPrefWidth(110);

        TableColumn<Rental, Integer> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getRentalDays()).asObject());
        daysCol.setPrefWidth(70);

        TableColumn<Rental, Rental.RentalStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStatus()));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Rental.RentalStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText(item.name());
                    setStyle("-fx-font-weight: bold;");
                    switch (item) {
                        case PENDING -> setTextFill(Color.web("#d29922"));
                        case CONFIRMED -> setTextFill(Color.web("#58a6ff"));
                        case ACTIVE -> setTextFill(Color.web("#3fb950"));
                        case COMPLETED -> setTextFill(Color.web("#8b949e"));
                        case CANCELLED -> setTextFill(Color.web("#f85149"));
                        case OVERDUE -> setTextFill(Color.web("#ff3366"));
                    }
                }
            }
        });
        statusCol.setPrefWidth(110);

        TableColumn<Rental, Double> totalCol = new TableColumn<>("Total Cost");
        totalCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getTotalCost()).asObject());
        totalCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText("$" + String.format("%,.2f", item));
                    setTextFill(Color.web("#a371f7"));
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        totalCol.setPrefWidth(100);

        rentalTable.getColumns().addAll(idCol, vehicleCol, customerCol, startCol, endCol, daysCol, statusCol, totalCol);

        HBox actions = new HBox(12);
        Button confirmBtn = new Button("Confirm Rental");
        confirmBtn.setOnAction(e -> {
            Rental r = rentalTable.getSelectionModel().getSelectedItem();
            if (r != null && r.getStatus() == Rental.RentalStatus.PENDING) {
                r.confirm();
                persistenceService.saveAll();
                refreshAllData();
            }
        });

        Button startBtn = new Button("Start Rental");
        startBtn.setOnAction(e -> {
            Rental r = rentalTable.getSelectionModel().getSelectedItem();
            if (r != null && (r.getStatus() == Rental.RentalStatus.CONFIRMED || r.getStatus() == Rental.RentalStatus.PENDING)) {
                r.start();
                persistenceService.saveAll();
                refreshAllData();
            }
        });

        Button completeBtn = new Button("Complete Return");
        completeBtn.getStyleClass().add("primary-button");
        completeBtn.setOnAction(e -> {
            Rental r = rentalTable.getSelectionModel().getSelectedItem();
            if (r != null && r.getStatus() == Rental.RentalStatus.ACTIVE) {
                showCompleteRentalDialog(r);
            }
        });

        Button cancelBtn = new Button("Cancel Rental");
        cancelBtn.getStyleClass().add("danger-button");
        cancelBtn.setOnAction(e -> {
            Rental r = rentalTable.getSelectionModel().getSelectedItem();
            if (r != null && r.getStatus() != Rental.RentalStatus.COMPLETED && r.getStatus() != Rental.RentalStatus.CANCELLED) {
                service.cancelRental(r.getRentalId());
                persistenceService.saveAll();
                refreshAllData();
            }
        });

        actions.getChildren().addAll(confirmBtn, startBtn, completeBtn, cancelBtn);

        root.getChildren().addAll(toolbar, rentalTable, actions);
        VBox.setVgrow(rentalTable, Priority.ALWAYS);

        return root;
    }

    private VBox createCustomersTabContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #0d1117;");

        HBox toolbar = new HBox(14);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search name, email, phone, license...");
        searchField.setPrefWidth(300);

        searchField.textProperty().addListener((obs, o, n) -> {
            String query = n == null ? "" : n.trim().toLowerCase();
            if (query.isEmpty()) {
                customerList.setAll(service.getAllCustomers());
            } else {
                customerList.setAll(service.getAllCustomers().stream()
                    .filter(c -> c.getName().toLowerCase().contains(query) ||
                                 c.getEmail().toLowerCase().contains(query) ||
                                 c.getPhone().toLowerCase().contains(query) ||
                                 c.getLicenseNumber().toLowerCase().contains(query))
                    .collect(Collectors.toList()));
            }
        });

        Button addBtn = new Button("➕ Add Customer");
        addBtn.getStyleClass().add("primary-button");
        addBtn.setOnAction(e -> showAddCustomerDialog());

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> refreshAllData());

        toolbar.getChildren().addAll(searchField, addBtn, refreshBtn);

        customerTable = new TableView<>();
        customerList = FXCollections.observableArrayList();
        customerTable.setItems(customerList);
        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Customer, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(80);

        TableColumn<Customer, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(140);

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        emailCol.setPrefWidth(160);

        TableColumn<Customer, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        phoneCol.setPrefWidth(110);

        TableColumn<Customer, String> licenseCol = new TableColumn<>("License");
        licenseCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLicenseNumber()));
        licenseCol.setPrefWidth(110);

        TableColumn<Customer, Integer> rentalsCol = new TableColumn<>("Rentals");
        rentalsCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalRentals()).asObject());
        rentalsCol.setPrefWidth(80);

        TableColumn<Customer, Double> spentCol = new TableColumn<>("Total Spent");
        spentCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getTotalSpent()).asObject());
        spentCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText("$" + String.format("%,.2f", item));
                    setTextFill(Color.web("#38d9a9"));
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        spentCol.setPrefWidth(110);

        TableColumn<Customer, LocalDate> memberCol = new TableColumn<>("Member Since");
        memberCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMemberSince()));
        memberCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                if (empty || item == null) setText("");
                else setText(item.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
                setTextFill(Color.web("#ffffff"));
            }
        });
        memberCol.setPrefWidth(110);

        customerTable.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, licenseCol, rentalsCol, spentCol, memberCol);

        root.getChildren().addAll(toolbar, customerTable);
        VBox.setVgrow(customerTable, Priority.ALWAYS);

        return root;
    }

    private Node createReportsTabContent() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #0d1117;");

        Label title = new Label("📈 Business Analytics & Performance");
        title.getStyleClass().add("panel-title");
        title.setStyle("-fx-font-size: 20px;");

        VBox revChartBox = createChartBox("Revenue by Vehicle Type ($)", createRevenueChart());
        BarChart<String, Number> utilChart = createUtilizationChart();
        VBox utilChartBox = createChartBox("Vehicle Utilization Rate (%)", utilChart);

        HBox chartsRow = new HBox(20, revChartBox, utilChartBox);

        TableView<Vehicle> summaryTable = new TableView<>();
        summaryTable.setItems(vehicleList);
        summaryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Vehicle, String> vTypeCol = new TableColumn<>("Type");
        vTypeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleType().getDisplayName()));

        TableColumn<Vehicle, String> vBrandCol = new TableColumn<>("Brand");
        vBrandCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBrand()));

        TableColumn<Vehicle, String> vModelCol = new TableColumn<>("Model");
        vModelCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModel()));

        TableColumn<Vehicle, Double> vUtilCol = new TableColumn<>("Utilization %");
        vUtilCol.setCellValueFactory(c -> {
            double rate = service.getVehicleUtilizationRate(c.getValue().getId());
            return new SimpleDoubleProperty(rate).asObject();
        });
        vUtilCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText(String.format("%.1f%%", item));
                setTextFill(Color.web("#58a6ff"));
            }
        });

        TableColumn<Vehicle, Long> vRentalsCol = new TableColumn<>("Total Rentals");
        vRentalsCol.setCellValueFactory(c -> new SimpleLongProperty(
                service.getVehicleRentals(c.getValue().getId()).size()).asObject());

        TableColumn<Vehicle, Double> vRevenueCol = new TableColumn<>("Revenue ($)");
        vRevenueCol.setCellValueFactory(c -> {
            double rev = service.getVehicleRentals(c.getValue().getId()).stream()
                    .filter(r -> r.getStatus() == Rental.RentalStatus.COMPLETED)
                    .mapToDouble(Rental::getTotalCost)
                    .sum();
            return new SimpleDoubleProperty(rev).asObject();
        });
        vRevenueCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText("$" + String.format("%,.2f", item));
                setTextFill(Color.web("#38d9a9"));
            }
        });

        summaryTable.getColumns().addAll(vTypeCol, vBrandCol, vModelCol, vUtilCol, vRentalsCol, vRevenueCol);

        VBox summaryBox = createChartBox("Vehicle Performance Overview", summaryTable);

        root.getChildren().addAll(title, chartsRow, summaryBox);
        return new ScrollPane(root);
    }

    private BarChart<String, Number> createUtilizationChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Vehicle");
        yAxis.setLabel("Utilization %");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(true);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Vehicle v : service.getAllVehicles()) {
            double rate = service.getVehicleUtilizationRate(v.getId());
            series.getData().add(new XYChart.Data<>(v.getBrand() + " " + v.getModel(), rate));
        }
        chart.getData().add(series);
        return chart;
    }

    private VBox createRecentActivityBox() {
        VBox box = new VBox(12);
        box.getStyleClass().add("panel-card");

        Label title = new Label("🕐  Recent Activity Log");
        title.getStyleClass().add("panel-title");

        ListView<String> activityList = new ListView<>();
        activityList.setPrefHeight(180);

        List<Rental> rentals = service.getAllRentals();
        if (rentals.isEmpty()) {
            activityList.getItems().add("No recent activity recorded.");
        } else {
            for (Rental r : rentals.stream().limit(10).toList()) {
                Vehicle v = service.getVehicle(r.getVehicleId());
                String vName = v != null ? v.getBrand() + " " + v.getModel() : "Vehicle";
                activityList.getItems().add(String.format("%s — %s rented %s [%s]",
                        r.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
                        r.getCustomerName(),
                        vName,
                        r.getStatus()));
            }
        }

        box.getChildren().addAll(title, activityList);
        return box;
    }

    private void showAddVehicleDialog() {
        Stage dialog = new Stage();
        dialog.initOwner(primaryStage);
        dialog.setTitle("Add New Vehicle");
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox content = new VBox(14);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #161b22;");

        Label title = new Label("➕  Add New Vehicle");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        ComboBox<VehicleType> typeCombo = new ComboBox<>(FXCollections.observableArrayList(VehicleType.values()));
        typeCombo.setPromptText("Select Vehicle Type");
        typeCombo.setPrefWidth(300);

        TextField brandField = createField("Brand (e.g. Toyota)");
        TextField modelField = createField("Model (e.g. Camry)");
        TextField yearField = createField("Year (e.g. 2024)");
        TextField plateField = createField("License Plate");
        TextField rateField = createField("Daily Rate ($)");
        TextField colorField = createField("Color");
        TextField mileageField = createField("Mileage");
        ComboBox<String> fuelCombo = new ComboBox<>(FXCollections.observableArrayList("GASOLINE", "DIESEL", "HYBRID", "ELECTRIC"));
        fuelCombo.setValue("GASOLINE");

        VBox dynamicFields = new VBox(10);

        typeCombo.setOnAction(e -> {
            dynamicFields.getChildren().clear();
            VehicleType type = typeCombo.getValue();
            if (type == null) return;

            switch (type) {
                case SEDAN -> {
                    TextField doorsField = createField("Number of Doors (e.g. 4)");
                    TextField bodyStyleField = createField("Body Style (SEDAN/COUPE/HATCHBACK)");
                    CheckBox sunroof = new CheckBox("Sunroof");
                    CheckBox leather = new CheckBox("Leather Seats");
                    dynamicFields.getChildren().addAll(doorsField, bodyStyleField, sunroof, leather);
                }
                case SUV -> {
                    ComboBox<String> sizeCombo = new ComboBox<>(FXCollections.observableArrayList("COMPACT", "MID_SIZE", "FULL_SIZE"));
                    sizeCombo.setValue("MID_SIZE");
                    CheckBox awd = new CheckBox("4-Wheel Drive");
                    CheckBox thirdRow = new CheckBox("Third Row Seating");
                    CheckBox roofRack = new CheckBox("Roof Rack");
                    TextField towField = createField("Towing Capacity (lbs)");
                    dynamicFields.getChildren().addAll(sizeCombo, awd, thirdRow, roofRack, towField);
                }
                case VAN -> {
                    TextField cargoField = createField("Cargo Capacity (cu ft)");
                    TextField seatsField = createField("Seating Capacity");
                    CheckBox sliding = new CheckBox("Sliding Door");
                    CheckBox rearAC = new CheckBox("Rear AC");
                    ComboBox<String> vanTypeCombo = new ComboBox<>(FXCollections.observableArrayList("CARGO", "PASSENGER", "MINIVAN"));
                    vanTypeCombo.setValue("PASSENGER");
                    dynamicFields.getChildren().addAll(cargoField, seatsField, sliding, rearAC, vanTypeCombo);
                }
                case MOTORCYCLE -> {
                    TextField ccField = createField("Engine CC (e.g. 600)");
                    ComboBox<String> mcTypeCombo = new ComboBox<>(FXCollections.observableArrayList("SPORT", "CRUISER", "TOURING", "ADVENTURE", "SCOOTER"));
                    mcTypeCombo.setValue("SPORT");
                    CheckBox abs = new CheckBox("ABS");
                    CheckBox sidecar = new CheckBox("Sidecar");
                    dynamicFields.getChildren().addAll(ccField, mcTypeCombo, abs, sidecar);
                }
            }
        });

        HBox buttons = new HBox(12);
        Button saveBtn = new Button("Save Vehicle");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> {
            try {
                VehicleType type = typeCombo.getValue();
                if (type == null) {
                    showAlert(Alert.AlertType.ERROR, "Validation Error", "Please select a vehicle type.");
                    return;
                }
                String brand = brandField.getText().trim();
                String model = modelField.getText().trim();
                int year = Integer.parseInt(yearField.getText().trim());
                String plate = plateField.getText().trim();
                double rate = Double.parseDouble(rateField.getText().trim());
                String color = colorField.getText().trim();
                int mileage = Integer.parseInt(mileageField.getText().trim());
                String fuel = fuelCombo.getValue();

                Vehicle vehicle = null;
                switch (type) {
                    case SEDAN -> {
                        int doors = Integer.parseInt(((TextField) dynamicFields.getChildren().get(0)).getText().trim());
                        String bodyStyle = ((TextField) dynamicFields.getChildren().get(1)).getText().trim();
                        boolean sunroof = ((CheckBox) dynamicFields.getChildren().get(2)).isSelected();
                        boolean leather = ((CheckBox) dynamicFields.getChildren().get(3)).isSelected();
                        vehicle = new Sedan(brand, model, year, plate, rate, color, mileage, fuel, doors, bodyStyle.isEmpty() ? "SEDAN" : bodyStyle.toUpperCase(), "AUTOMATIC", sunroof, leather);
                    }
                    case SUV -> {
                        String sizeCat = ((ComboBox<String>) dynamicFields.getChildren().get(0)).getValue();
                        boolean awd = ((CheckBox) dynamicFields.getChildren().get(1)).isSelected();
                        boolean thirdRow = ((CheckBox) dynamicFields.getChildren().get(2)).isSelected();
                        boolean roof = ((CheckBox) dynamicFields.getChildren().get(3)).isSelected();
                        String towText = ((TextField) dynamicFields.getChildren().get(4)).getText().trim();
                        int tow = towText.isEmpty() ? 0 : Integer.parseInt(towText);
                        vehicle = new SUV(brand, model, year, plate, rate, color, mileage, fuel, sizeCat, awd, thirdRow, roof, tow);
                    }
                    case VAN -> {
                        int cargo = Integer.parseInt(((TextField) dynamicFields.getChildren().get(0)).getText().trim());
                        int seats = Integer.parseInt(((TextField) dynamicFields.getChildren().get(1)).getText().trim());
                        boolean sliding = ((CheckBox) dynamicFields.getChildren().get(2)).isSelected();
                        boolean rearAC = ((CheckBox) dynamicFields.getChildren().get(3)).isSelected();
                        String vanType = ((ComboBox<String>) dynamicFields.getChildren().get(4)).getValue();
                        vehicle = new Van(brand, model, year, plate, rate, color, mileage, fuel, cargo, seats, sliding, rearAC, vanType);
                    }
                    case MOTORCYCLE -> {
                        int cc = Integer.parseInt(((TextField) dynamicFields.getChildren().get(0)).getText().trim());
                        String mcType = ((ComboBox<String>) dynamicFields.getChildren().get(1)).getValue();
                        boolean abs = ((CheckBox) dynamicFields.getChildren().get(2)).isSelected();
                        boolean sidecar = ((CheckBox) dynamicFields.getChildren().get(3)).isSelected();
                        vehicle = new Motorcycle(brand, model, year, plate, rate, color, mileage, fuel, cc, mcType, abs, sidecar);
                    }
                }

                if (vehicle != null) {
                    service.addVehicle(vehicle);
                    persistenceService.saveAll();
                    refreshAllData();
                    dialog.close();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Vehicle added successfully!");
                }
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Please fill in all required fields with valid values.");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());
        buttons.getChildren().addAll(saveBtn, cancelBtn);

        content.getChildren().addAll(title, typeCombo, brandField, modelField, yearField, plateField,
                rateField, colorField, mileageField, fuelCombo, dynamicFields, buttons);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll, 460, 620);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showEditVehicleDialog(Vehicle vehicle) {
        if (vehicle == null) return;

        Stage dialog = new Stage();
        dialog.initOwner(primaryStage);
        dialog.setTitle("Edit Vehicle: " + vehicle.getBrand() + " " + vehicle.getModel());
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #161b22;");

        Label title = new Label("✏️  Edit Vehicle Settings");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        TextField rateField = createField("Daily Rate ($)");
        rateField.setText(String.valueOf(vehicle.getBaseRatePerDay()));

        TextField mileageField = createField("Mileage");
        mileageField.setText(String.valueOf(vehicle.getMileage()));

        CheckBox availCheck = new CheckBox("Vehicle Available for Rent");
        availCheck.setSelected(vehicle.isAvailable());

        HBox buttons = new HBox(12);
        Button saveBtn = new Button("Save Changes");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> {
            try {
                double newRate = Double.parseDouble(rateField.getText().trim());
                int newMileage = Integer.parseInt(mileageField.getText().trim());
                vehicle.setBaseRatePerDay(newRate);
                vehicle.setMileage(newMileage);
                vehicle.setAvailable(availCheck.isSelected());

                persistenceService.saveAll();
                refreshAllData();
                dialog.close();
                showAlert(Alert.AlertType.INFORMATION, "Saved", "Vehicle details updated successfully!");
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Error", "Invalid numeric values entered.");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());
        buttons.getChildren().addAll(saveBtn, cancelBtn);

        content.getChildren().addAll(title, new Label("Daily Rate ($):"), rateField, new Label("Mileage:"), mileageField, availCheck, buttons);

        Scene scene = new Scene(content, 400, 340);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private TextField createField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefWidth(300);
        return field;
    }

    private void showAddCustomerDialog() {
        Stage dialog = new Stage();
        dialog.initOwner(primaryStage);
        dialog.setTitle("Add New Customer");
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox content = new VBox(14);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #161b22;");

        Label title = new Label("➕  Add New Customer");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        TextField nameField = createField("Full Name");
        TextField emailField = createField("Email Address");
        TextField phoneField = createField("Phone Number");
        TextField licenseField = createField("Driver's License Number");

        HBox buttons = new HBox(12);
        Button saveBtn = new Button("Save Customer");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> {
            if (!nameField.getText().trim().isEmpty() && !emailField.getText().trim().isEmpty()) {
                Customer c = new Customer(
                        "C" + String.format("%03d", service.getAllCustomers().size() + 1),
                        nameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        licenseField.getText().trim()
                );
                service.addCustomer(c);
                persistenceService.saveAll();
                refreshAllData();
                dialog.close();
            } else {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Name and Email are required.");
            }
        });
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());
        buttons.getChildren().addAll(saveBtn, cancelBtn);

        content.getChildren().addAll(title, nameField, emailField, phoneField, licenseField, buttons);

        Scene scene = new Scene(content, 420, 360);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showNewRentalDialog() {
        Stage dialog = new Stage();
        dialog.initOwner(primaryStage);
        dialog.setTitle("New Rental");
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox content = new VBox(14);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #161b22;");

        Label title = new Label("📋  Create New Rental");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        ComboBox<Vehicle> vehicleCombo = new ComboBox<>(FXCollections.observableArrayList(service.getAvailableVehicles()));
        vehicleCombo.setPromptText("Select Vehicle");
        vehicleCombo.setPrefWidth(380);
        vehicleCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Vehicle item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getBrand() + " " + item.getModel() + " (" + item.getVehicleType().getDisplayName() + ") - $" + item.getBaseRatePerDay() + "/day");
            }
        });
        vehicleCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Vehicle item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getBrand() + " " + item.getModel() + " (" + item.getVehicleType().getDisplayName() + ")");
            }
        });

        ComboBox<Customer> customerCombo = new ComboBox<>(FXCollections.observableArrayList(service.getAllCustomers()));
        customerCombo.setPromptText("Select Customer");
        customerCombo.setPrefWidth(380);
        customerCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName() + " (" + item.getEmail() + ")");
            }
        });
        customerCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName());
            }
        });

        DatePicker startDate = new DatePicker(LocalDate.now().plusDays(1));
        DatePicker endDate = new DatePicker(LocalDate.now().plusDays(3));

        HBox buttons = new HBox(12);
        Button createBtn = new Button("Create Rental");
        createBtn.getStyleClass().add("primary-button");
        createBtn.setOnAction(e -> {
            if (vehicleCombo.getValue() != null && customerCombo.getValue() != null) {
                try {
                    Rental rental = service.createRental(
                            customerCombo.getValue().getId(),
                            vehicleCombo.getValue().getId(),
                            startDate.getValue(),
                            endDate.getValue()
                    );
                    persistenceService.saveAll();
                    refreshAllData();
                    dialog.close();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Rental created successfully! Total: $" + String.format("%,.2f", rental.getTotalCost()));
                } catch (Exception ex) {
                    showAlert(Alert.AlertType.ERROR, "Rental Error", ex.getMessage());
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Please select both a vehicle and a customer.");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());
        buttons.getChildren().addAll(createBtn, cancelBtn);

        content.getChildren().addAll(title, new Label("Vehicle:"), vehicleCombo, new Label("Customer:"), customerCombo,
                new Label("Start Date:"), startDate, new Label("End Date:"), endDate, buttons);

        Scene scene = new Scene(content, 440, 440);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showCompleteRentalDialog(Rental rental) {
        Stage dialog = new Stage();
        dialog.initOwner(primaryStage);
        dialog.setTitle("Complete Rental");
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #161b22;");

        Label title = new Label("✅  Complete Vehicle Return");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        DatePicker returnDatePicker = new DatePicker(LocalDate.now());

        Button completeBtn = new Button("Mark Returned");
        completeBtn.getStyleClass().add("primary-button");
        completeBtn.setOnAction(e -> {
            service.completeRental(rental.getRentalId(), returnDatePicker.getValue());
            persistenceService.saveAll();
            refreshAllData();
            dialog.close();
            showAlert(Alert.AlertType.INFORMATION, "Completed", "Rental completed! Total cost updated.");
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttons = new HBox(12, completeBtn, cancelBtn);
        content.getChildren().addAll(title, new Label("Select Actual Return Date:"), returnDatePicker, buttons);

        Scene scene = new Scene(content, 380, 240);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showRentVehicleDialog(Vehicle vehicle) {
        if (vehicle == null || !vehicle.isAvailable()) {
            showAlert(Alert.AlertType.WARNING, "Not Available", "This vehicle is not available for rent.");
            return;
        }
        showNewRentalDialog();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(primaryStage);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}