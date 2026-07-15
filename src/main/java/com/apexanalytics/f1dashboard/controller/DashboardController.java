package com.apexanalytics.f1dashboard.controller;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.apexanalytics.f1dashboard.model.Driver;
import com.apexanalytics.f1dashboard.model.RaceSession;
import com.apexanalytics.f1dashboard.service.OpenF1DataService;
import com.apexanalytics.f1dashboard.service.StrategyEngine;
import com.apexanalytics.f1dashboard.ui.PitWallDashboard;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DashboardController {
    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    private BorderPane dashboardRoot;
    private RaceSession currentSession;
    private OpenF1DataService dataService;
    private StrategyEngine strategyEngine;
    private List<Driver> drivers;
    private AnimationTimer updateTimer;

    private Label clockLabel;
    private Label weatherLabel;
    private Label statusLabel;
    private TableView<Driver> leaderboardTable;
    private VBox telemetryPanel;
    private VBox stintVisualizerPanel;
    private Canvas circuitMapCanvas;
    private Slider raceProgressSlider;
    private Label lapCounterLabel;
    private ComboBox<String> driverFilterCombo;
    private Driver selectedDriver;
    private int currentLap = 1;
    private double estimatedLapTime = 95.5; // seconds
    private AnimationTimer raceProgressTimer;
    private long lastUpdateTime = 0;
    private static final long UPDATE_INTERVAL = 500000000; // 0.5 seconds in nanoseconds
    private boolean isRacePaused = false;
    private Button pausePlayButton;

    public DashboardController(RaceSession session) {
        this.currentSession = session;
        this.dataService = new OpenF1DataService();
        this.strategyEngine = new StrategyEngine();
        this.drivers = new ArrayList<>();

        logger.info("Dashboard Controller initialized for session: {}", session.getRaceName());
    }

    public BorderPane createDashboard() {
        dashboardRoot = new BorderPane();
        dashboardRoot.setStyle("-fx-background-color: #15151E;");

        // Create all panels
        VBox topBar = createTopBar();
        VBox raceProgressBar = createRaceProgressBar();
        HBox mainContent = createMainContent();
        VBox bottomPanel = createBottomPanel();

        dashboardRoot.setTop(new VBox(topBar, raceProgressBar));
        dashboardRoot.setCenter(mainContent);
        dashboardRoot.setBottom(bottomPanel);

        // Load initial data
        loadSessionData();
        
        // Select first driver by default
        if (!drivers.isEmpty()) {
            selectedDriver = drivers.get(0);
        }

        // Start live update animation
        startLiveUpdates();

        return dashboardRoot;
    }

    private VBox createRaceProgressBar() {
        VBox progressBar = new VBox();
        progressBar.setPadding(new Insets(10, 15, 10, 15));
        progressBar.setSpacing(8);
        progressBar.setStyle("-fx-background-color: #0D0D14; -fx-border-color: #E10600; -fx-border-width: 0 0 1 0;");

        // Top row: Slider and lap counter
        HBox sliderRow = new HBox();
        sliderRow.setSpacing(15);
        sliderRow.setAlignment(Pos.CENTER_LEFT);

        Label sliderLabel = new Label("Race Progress:");
        sliderLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #B0B0B0;");

        raceProgressSlider = new Slider();
        raceProgressSlider.setMin(1);
        raceProgressSlider.setMax(currentSession.getLapCount());
        raceProgressSlider.setValue(1);
        raceProgressSlider.setStyle("-fx-font-size: 12px;");
        HBox.setHgrow(raceProgressSlider, Priority.ALWAYS);

        lapCounterLabel = new Label("Lap 1 / " + currentSession.getLapCount());
        lapCounterLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #E10600; -fx-font-weight: bold; -fx-min-width: 100;");

        pausePlayButton = new Button("⏸ PAUSE");
        pausePlayButton.setStyle("-fx-font-size: 11px; -fx-padding: 5 15 5 15; -fx-background-color: #E10600; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-cursor: hand;");
        pausePlayButton.setOnAction(e -> toggleRacePause());

        raceProgressSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            currentLap = newVal.intValue();
            lapCounterLabel.setText("Lap " + currentLap + " / " + currentSession.getLapCount());
            updateLapTimer();
            // Only update telemetry if race is playing, otherwise just update the display
            if (!isRacePaused) {
                updateDriverTelemetry();
            } else {
                updateTelemetryDisplay(); // Just refresh display without recalculating values
            }
            updateLeaderboardFilter();
        });
        
        // Start race progression timer
        startRaceProgressionTimer();

        sliderRow.getChildren().addAll(sliderLabel, raceProgressSlider, lapCounterLabel, pausePlayButton);

        // Bottom row: Driver filter
        HBox filterRow = new HBox();
        filterRow.setSpacing(15);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        Label filterLabel = new Label("Show Drivers:");
        filterLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #B0B0B0;");

        driverFilterCombo = new ComboBox<>();
        driverFilterCombo.getItems().addAll("All Drivers", "Top 5", "Top 10");
        driverFilterCombo.setValue("All Drivers");
        driverFilterCombo.setStyle("-fx-font-size: 11px;");
        driverFilterCombo.setOnAction(e -> updateLeaderboardFilter());

        filterRow.getChildren().addAll(filterLabel, driverFilterCombo);

        progressBar.getChildren().addAll(sliderRow, filterRow);
        return progressBar;
    }

    private VBox createTopBar() {
        VBox topBar = new VBox();
        topBar.setPadding(new Insets(15));
        topBar.setSpacing(10);
        topBar.setStyle("-fx-background-color: linear-gradient(to bottom, #1a1a24 0%, #15151E 100%); " +
                "-fx-border-color: #E10600; -fx-border-width: 0 0 2 0;");

        // First row: Session info and status
        HBox infoRow = new HBox();
        infoRow.setSpacing(30);
        infoRow.setAlignment(Pos.CENTER_LEFT);

        Label sessionTitle = new Label(currentSession.getRaceName() + " - " + currentSession.getLocation());
        sessionTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF; -fx-font-family: 'Titillium Web', Arial;");

        statusLabel = new Label("STATUS: LIVE 🔴");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #E10600; -fx-font-weight: bold;");

        infoRow.getChildren().addAll(sessionTitle, statusLabel);

        // Second row: Clock, Weather, Mock Mode indicator
        HBox liveDataRow = new HBox();
        liveDataRow.setSpacing(40);
        liveDataRow.setAlignment(Pos.CENTER_LEFT);

        clockLabel = new Label("LAP TIME: 01:35");
        clockLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #FFFFFF; -fx-font-weight: bold;");

        Label remainingLabel = new Label("⏱ Remaining: 07:30");
        remainingLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #E10600;");

        weatherLabel = new Label("🌤 22°C • Clear");
        weatherLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #FFFFFF;");

        Label mockIndicator = new Label(dataService.isMockMode() ? "📊 MOCK MODE (API Offline)" : "✓ Live API Connection");
        mockIndicator.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (dataService.isMockMode() ? "#FFA500" : "#00FF00") + ";");

        liveDataRow.getChildren().addAll(clockLabel, remainingLabel, weatherLabel, mockIndicator);

        topBar.getChildren().addAll(infoRow, liveDataRow);
        return topBar;
    }

    private HBox createMainContent() {
        HBox mainContent = new HBox();
        mainContent.setSpacing(15);
        mainContent.setPadding(new Insets(15));
        mainContent.setStyle("-fx-background-color: #15151E;");

        // Left Panel: Leaderboard
        VBox leftPanel = createLeftPanel();
        
        // Center Panel: Circuit Map with Drivers
        VBox mapPanel = createCircuitMapPanel();
        
        // Right Panel: Telemetry
        telemetryPanel = createCenterPanel();

        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        HBox.setHgrow(mapPanel, Priority.ALWAYS);
        HBox.setHgrow(telemetryPanel, Priority.ALWAYS);

        mainContent.getChildren().addAll(leftPanel, mapPanel, telemetryPanel);
        return mainContent;
    }

    private VBox createCircuitMapPanel() {
        VBox mapPanel = new VBox();
        mapPanel.setPadding(new Insets(15));
        mapPanel.setStyle("-fx-border-color: #E10600; -fx-border-width: 1; " +
                "-fx-background-color: #0f0f18;");
        mapPanel.setSpacing(10);

        Label title = new Label("CIRCUIT MAP");
        title.setStyle("-fx-font-size: 14px; -fx-text-fill: #E10600; -fx-font-weight: bold;");

        circuitMapCanvas = new Canvas(300, 400);
        circuitMapCanvas.setStyle("-fx-border-color: #333333; -fx-border-width: 1;");
        
        // Draw circuit map
        drawCircuitMap(circuitMapCanvas);

        VBox.setVgrow(circuitMapCanvas, Priority.ALWAYS);
        mapPanel.getChildren().addAll(title, circuitMapCanvas);
        return mapPanel;
    }

    private void drawCircuitMap(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        // Clear canvas
        gc.setFill(javafx.scene.paint.Color.web("#0f0f18"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        // Draw grass background
        gc.setFill(javafx.scene.paint.Color.web("#1a3a1a"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        // Create realistic F1 circuit path (Singapore-inspired layout with multiple corners)
        double[] trackX = {30, 80, 120, 150, 170, 180, 170, 140, 110, 70, 40, 25, 30, 50, 80, 110, 130, 140, 130, 100, 60, 30};
        double[] trackY = {50, 40, 50, 80, 130, 180, 230, 270, 300, 310, 280, 200, 120, 80, 60, 50, 80, 140, 200, 250, 300, 220};
        
        // Draw track as a closed path with multiple corners
        gc.setStroke(javafx.scene.paint.Color.web("#E10600"));
        gc.setLineWidth(8);
        gc.beginPath();
        gc.moveTo(trackX[0], trackY[0]);
        for (int i = 1; i < trackX.length; i++) {
            gc.lineTo(trackX[i], trackY[i]);
        }
        gc.closePath();
        gc.stroke();
        
        // Draw inner track boundary (grass/run-off area)
        gc.setStroke(javafx.scene.paint.Color.web("#2a4a2a"));
        gc.setLineWidth(1);
        gc.beginPath();
        gc.moveTo(trackX[0] + 4, trackY[0] + 2);
        for (int i = 1; i < trackX.length; i++) {
            double dx = trackX[i] - trackX[i-1];
            double dy = trackY[i] - trackY[i-1];
            double len = Math.sqrt(dx*dx + dy*dy);
            if (len > 0) {
                double px = -dy / len * 3;
                double py = dx / len * 3;
                if (i == 1) gc.moveTo(trackX[i-1] + px, trackY[i-1] + py);
                gc.lineTo(trackX[i] + px, trackY[i] + py);
            }
        }
        gc.stroke();
        
        // Draw DRS zones (long straights in white)
        gc.setStroke(javafx.scene.paint.Color.web("#FFFFFF"));
        gc.setLineWidth(1);
        gc.setLineDashes(2, 2);
        // Main straight
        gc.strokeLine(30, 50, 30, 220);
        // Another DRS zone
        gc.strokeLine(140, 50, 140, 140);
        gc.setLineDashes(0);
        
        // Draw pit lane (yellow striped area)
        gc.setStroke(javafx.scene.paint.Color.web("#FFD700"));
        gc.setLineWidth(2);
        gc.strokeLine(20, 150, 35, 150);
        gc.setFill(javafx.scene.paint.Color.web("#FFD700"));
        gc.setFont(new javafx.scene.text.Font("Arial", 8));
        gc.fillText("PIT", 18, 145);
        
        // Draw corner names on the circuit
        gc.setFill(javafx.scene.paint.Color.web("#AAAAAA"));
        gc.setFont(new javafx.scene.text.Font("Arial", 7));
        gc.fillText("T1", 110, 55);
        gc.fillText("T3", 160, 75);
        gc.fillText("T5", 175, 160);
        gc.fillText("T7", 150, 280);
        gc.fillText("T9", 50, 315);
        gc.fillText("T12", 20, 180);
        
        // Draw driver positions on the realistic track
        for (Driver driver : drivers) {
            if (driver.getPosition() <= 10) {
                // Map driver position to a point on the track
                double trackProgress = (double) (driver.getPosition() - 1) / 10.0;
                int pointIndex = (int) (trackProgress * trackX.length);
                pointIndex = Math.min(pointIndex, trackX.length - 1);
                
                double x = trackX[pointIndex];
                double y = trackY[pointIndex];
                
                // Add some variation based on lap
                double lapVariation = (currentLap % 1.0) * 5;
                x += Math.sin(lapVariation) * 2;
                
                // Draw driver bubble background
                gc.setFill(javafx.scene.paint.Color.web("#E10600"));
                gc.fillOval(x - 6, y - 6, 12, 12);
                
                // Draw 3-letter driver code
                gc.setFill(javafx.scene.paint.Color.web("#FFFFFF"));
                gc.setFont(new javafx.scene.text.Font("Arial", 8));
                String driverCode = driver.getThreeLetterCode();
                double textWidth = driverCode.length() * 3;
                gc.fillText(driverCode, x - textWidth / 2 + 2, y + 3);
            }
        }
    }

    private VBox createLeftPanel() {
        VBox leftPanel = new VBox();
        leftPanel.setPadding(new Insets(15));
        leftPanel.setStyle("-fx-border-color: #E10600; -fx-border-width: 1; " +
                "-fx-background-color: linear-gradient(to bottom right, #1a1a24 0%, #0f0f18 100%);");
        leftPanel.setSpacing(10);

        Label title = new Label("LIVE LEADERBOARD");
        title.setStyle("-fx-font-size: 14px; -fx-text-fill: #E10600; -fx-font-weight: bold;");

        leaderboardTable = new TableView<>();
        leaderboardTable.setStyle("-fx-control-inner-background: #0f0f18; -fx-text-fill: #FFFFFF;");
        leaderboardTable.setPrefHeight(300);

        TableColumn<Driver, Integer> posColumn = new TableColumn<>("POS");
        posColumn.setCellValueFactory(cellData -> 
            javafx.beans.binding.Bindings.createObjectBinding(() -> cellData.getValue().getPosition()));
        posColumn.setStyle("-fx-text-alignment: CENTER;");

        TableColumn<Driver, String> driverColumn = new TableColumn<>("DRIVER");
        driverColumn.setCellValueFactory(cellData -> 
            javafx.beans.binding.Bindings.createObjectBinding(() -> cellData.getValue().getDriverName()));

        TableColumn<Driver, String> teamColumn = new TableColumn<>("TEAM");
        teamColumn.setCellValueFactory(cellData -> 
            javafx.beans.binding.Bindings.createObjectBinding(() -> cellData.getValue().getTeamName()));

        TableColumn<Driver, String> tireColumn = new TableColumn<>("TIRE");
        tireColumn.setCellValueFactory(cellData -> 
            javafx.beans.binding.Bindings.createObjectBinding(() -> cellData.getValue().getTireCompound()));

        TableColumn<Driver, Double> gapColumn = new TableColumn<>("GAP");
        gapColumn.setCellValueFactory(cellData -> 
            javafx.beans.binding.Bindings.createObjectBinding(() -> cellData.getValue().getGapToLeader()));

        leaderboardTable.getColumns().addAll(posColumn, driverColumn, teamColumn, tireColumn, gapColumn);

        // Add selection listener
        leaderboardTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedDriver = newVal;
                updateTelemetryDisplay();
            }
        });

        VBox.setVgrow(leaderboardTable, Priority.ALWAYS);
        leftPanel.getChildren().addAll(title, leaderboardTable);
        return leftPanel;
    }

    private VBox createCenterPanel() {
        VBox centerPanel = new VBox();
        centerPanel.setPadding(new Insets(15));
        centerPanel.setSpacing(10);
        centerPanel.setStyle("-fx-border-color: #E10600; -fx-border-width: 1; " +
                "-fx-background-color: linear-gradient(to bottom right, #1a1a24 0%, #0f0f18 100%);");

        Label title = new Label("LIVE TELEMETRY");
        title.setStyle("-fx-font-size: 14px; -fx-text-fill: #E10600; -fx-font-weight: bold;");

        // Telemetry gauges
        HBox gaugeRow1 = createGaugeRow("SPEED", "280", "km/h");
        HBox gaugeRow2 = createGaugeRow("RPM", "12000", "rpm");
        HBox gaugeRow3 = createGaugeRow("GEAR", "7", "");

        Label strategyLabel = new Label("STRATEGY: ✓ STABLE - Tire performance excellent");
        strategyLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #00FF00; -fx-wrap-text: true;");

        centerPanel.getChildren().addAll(title, gaugeRow1, gaugeRow2, gaugeRow3, 
                new Separator(), strategyLabel);
        VBox.setVgrow(centerPanel, Priority.ALWAYS);
        return centerPanel;
    }

    private HBox createGaugeRow(String label, String value, String unit) {
        HBox row = new HBox();
        row.setSpacing(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle("-fx-border-color: #333333; -fx-border-width: 1;");

        Label gaugeLabel = new Label(label);
        gaugeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #B0B0B0; -fx-min-width: 80;");

        Label gaugeValue = new Label(value + " " + unit);
        gaugeValue.setStyle("-fx-font-size: 16px; -fx-text-fill: #E10600; -fx-font-weight: bold; -fx-min-width: 100;");

        // Calculate progress based on gauge label type
        double progress = 0.5;
        String barColor = "#E10600";
        
        if (label.equals("SPEED")) {
            double speed = Double.parseDouble(value);
            progress = Math.min(speed / 300.0, 1.0); // 300 km/h max
            if (progress > 0.8) barColor = "#E10600"; // Red for high speed
            else if (progress > 0.5) barColor = "#FFA500"; // Orange for medium
            else barColor = "#00FF00"; // Green for lower
        } else if (label.equals("RPM")) {
            int rpm = Integer.parseInt(value);
            progress = Math.min(rpm / 13000.0, 1.0); // 13000 RPM max
            if (progress > 0.8) barColor = "#E10600"; // Red for high RPM
            else if (progress > 0.6) barColor = "#FFA500";
            else barColor = "#00FF00";
        } else if (label.equals("TIRE AGE")) {
            int age = Integer.parseInt(value);
            progress = Math.min(age / 60.0, 1.0); // 60 laps max lifespan
            if (progress > 0.8) barColor = "#FF4444"; // Very red when worn
            else if (progress > 0.6) barColor = "#FFA500"; // Orange when aging
            else barColor = "#00FF00"; // Green when fresh
        } else if (label.equals("GEAR")) {
            int gear = Integer.parseInt(value);
            progress = gear / 8.0; // Assuming max 8 gears
            barColor = "#00CCFF"; // Cyan for gear
        }

        ProgressBar gaugeBar = new ProgressBar(progress);
        gaugeBar.setPrefWidth(150);
        gaugeBar.setStyle("-fx-control-inner-background: #1a1a1a; " +
                "-fx-control-outer-background: " + barColor + ";");

        row.getChildren().addAll(gaugeLabel, gaugeValue, gaugeBar);
        return row;
    }

    private VBox createRightPanel() {
        VBox rightPanel = new VBox();
        rightPanel.setPadding(new Insets(15));
        rightPanel.setStyle("-fx-border-color: #E10600; -fx-border-width: 1; " +
                "-fx-background-color: linear-gradient(to bottom right, #1a1a24 0%, #0f0f18 100%);");
        rightPanel.setSpacing(10);

        Label title = new Label("SESSION INFO");
        title.setStyle("-fx-font-size: 14px; -fx-text-fill: #E10600; -fx-font-weight: bold;");

        VBox infoBox = new VBox();
        infoBox.setSpacing(8);

        Label circuitInfo = new Label("Circuit: " + currentSession.getCircuitLength() + " km");
        circuitInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #FFFFFF;");

        Label lapInfo = new Label("Total Laps: " + currentSession.getLapCount());
        lapInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #FFFFFF;");

        Label weatherInfo = new Label("Weather: " + currentSession.getWeather());
        weatherInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #FFFFFF;");

        infoBox.getChildren().addAll(circuitInfo, lapInfo, weatherInfo);
        rightPanel.getChildren().addAll(title, infoBox);
        return rightPanel;
    }

    private VBox createBottomPanel() {
        VBox bottomPanel = new VBox();
        bottomPanel.setPadding(new Insets(15));
        bottomPanel.setStyle("-fx-background-color: linear-gradient(to top, #0D0D14 0%, #15151E 100%); " +
                "-fx-border-color: #E10600; -fx-border-width: 2 0 0 0;");

        Label title = new Label("STINT VISUALIZER");
        title.setStyle("-fx-font-size: 14px; -fx-text-fill: #E10600; -fx-font-weight: bold;");

        stintVisualizerPanel = new VBox();
        stintVisualizerPanel.setSpacing(8);
        stintVisualizerPanel.setPrefHeight(80);

        // Example stint visualization
        HBox stintBar = createStintBar("Max Verstappen", "Soft", 25, "Medium", 35);
        stintVisualizerPanel.getChildren().add(stintBar);

        bottomPanel.getChildren().addAll(title, stintVisualizerPanel);
        return bottomPanel;
    }

    private HBox createStintBar(String driver, String stint1, int laps1, String stint2, int laps2) {
        HBox bar = new HBox();
        bar.setSpacing(2);
        bar.setPrefHeight(30);

        VBox driverLabel = new VBox();
        driverLabel.setPrefWidth(120);
        driverLabel.setAlignment(Pos.CENTER);
        Label name = new Label(driver);
        name.setStyle("-fx-font-size: 10px; -fx-text-fill: #FFFFFF;");
        driverLabel.getChildren().add(name);

        VBox stint1Box = new VBox();
        stint1Box.setPrefWidth(150);
        stint1Box.setStyle("-fx-background-color: #FFB81C; -fx-border-color: #FFD700;");
        stint1Box.setAlignment(Pos.CENTER);
        Label stint1Label = new Label(stint1 + " (" + laps1 + "L)");
        stint1Label.setStyle("-fx-font-size: 9px; -fx-text-fill: #000000;");
        stint1Box.getChildren().add(stint1Label);

        VBox stint2Box = new VBox();
        stint2Box.setPrefWidth(150);
        stint2Box.setStyle("-fx-background-color: #E0E0E0; -fx-border-color: #CCCCCC;");
        stint2Box.setAlignment(Pos.CENTER);
        Label stint2Label = new Label(stint2 + " (" + laps2 + "L)");
        stint2Label.setStyle("-fx-font-size: 9px; -fx-text-fill: #000000;");
        stint2Box.getChildren().add(stint2Label);

        bar.getChildren().addAll(driverLabel, stint1Box, stint2Box);
        return bar;
    }

    private void loadSessionData() {
        // Load drivers from API or mock data
        drivers.clear();
        Driver[] mockDrivers = {
            createDriver(1, "Max Verstappen", "Red Bull Racing", 1),
            createDriver(11, "Sergio Pérez", "Red Bull Racing", 2),
            createDriver(81, "Oscar Piastri", "McLaren", 3),
            createDriver(4, "Lando Norris", "McLaren", 4),
            createDriver(44, "Lewis Hamilton", "Mercedes", 5),
            createDriver(63, "George Russell", "Mercedes", 6)
        };

        for (Driver driver : mockDrivers) {
            drivers.add(driver);
        }

        leaderboardTable.getItems().setAll(drivers);
        logger.info("Loaded {} drivers", drivers.size());
    }

    private Driver createDriver(int id, String name, String team, int position) {
        Driver driver = new Driver(String.valueOf(id), name, team, position);
        driver.setCurrentSpeed(280 - (position * 5));
        driver.setCurrentGear(7);
        driver.setCurrentRPM(12000 - (position * 200));
        driver.setTireAge(12 + (position * 2));
        driver.setTireCompound(position <= 2 ? "Soft" : position <= 4 ? "Medium" : "Hard");
        driver.setGapToLeader(position == 1 ? 0 : position * 1.5);
        return driver;
    }

    private void startLiveUpdates() {
        updateTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Only update when race is playing
                if (!isRacePaused) {
                    // Update lap timer based on current lap
                    updateLapTimer();
                    
                    // Simulate live data updates only when racing
                    if (!drivers.isEmpty()) {
                        Driver leader = drivers.get(0);
                        // Very minimal variation for leader
                        leader.setCurrentSpeed(280 + (Math.random() * 2 - 1));
                        leader.setCurrentRPM((int)(12000 + (Math.random() * 50 - 25)));
                    }
                    
                    // Update selected driver telemetry
                    updateTelemetryDisplay();
                }
            }
        };
        updateTimer.start();
    }

    private void updateLeaderboardFilter() {
        String filter = driverFilterCombo.getValue();
        List<Driver> filteredDrivers = new ArrayList<>();
        
        if (filter.equals("Top 5")) {
            for (int i = 0; i < Math.min(5, drivers.size()); i++) {
                filteredDrivers.add(drivers.get(i));
            }
        } else if (filter.equals("Top 10")) {
            for (int i = 0; i < Math.min(10, drivers.size()); i++) {
                filteredDrivers.add(drivers.get(i));
            }
        } else {
            filteredDrivers.addAll(drivers);
        }
        
        leaderboardTable.getItems().setAll(filteredDrivers);
    }

    private void updateTelemetryDisplay() {
        if (selectedDriver == null && !drivers.isEmpty()) {
            selectedDriver = drivers.get(0);
        }
        
        if (selectedDriver != null) {
            telemetryPanel.getChildren().clear();
            
            Label title = new Label("LIVE TELEMETRY: " + selectedDriver.getDriverName());
            title.setStyle("-fx-font-size: 14px; -fx-text-fill: #E10600; -fx-font-weight: bold;");
            
            HBox gaugeRow1 = createGaugeRow("SPEED", String.format("%.0f", selectedDriver.getCurrentSpeed()), "km/h");
            HBox gaugeRow2 = createGaugeRow("RPM", String.valueOf(selectedDriver.getCurrentRPM()), "rpm");
            HBox gaugeRow3 = createGaugeRow("GEAR", String.valueOf(selectedDriver.getCurrentGear()), "");
            HBox gaugeRow4 = createGaugeRow("TIRE AGE", String.valueOf(selectedDriver.getTireAge()), "laps");
            
            String strategy = strategyEngine.getStrategyRecommendation(selectedDriver, currentLap, currentSession.getLapCount());
            Label strategyLabel = new Label("STRATEGY: " + strategy);
            strategyLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #00FF00; -fx-wrap-text: true;");
            
            Label posLabel = new Label("Position: " + selectedDriver.getPosition() + " | Team: " + selectedDriver.getTeamName());
            posLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #B0B0B0;");
            
            telemetryPanel.getChildren().addAll(title, posLabel, 
                    new Separator(), gaugeRow1, gaugeRow2, gaugeRow3, gaugeRow4,
                    new Separator(), strategyLabel);
        }
        
        // Update circuit map
        if (circuitMapCanvas != null) {
            drawCircuitMap(circuitMapCanvas);
        }
    }

    private void updateDriverTelemetry() {
        // Update each driver's telemetry based on race progress with smooth transitions
        for (Driver driver : drivers) {
            // Smooth progression factor with easing
            double progressFactor = (double) currentLap / currentSession.getLapCount();
            double easeProgression = progressFactor * progressFactor; // Ease-in curve for more natural feel
            
            // Speed: smooth degradation with minimal variations
            double baseSpeed = 280 - (driver.getPosition() * 2.5);
            double degradation = easeProgression * 20;
            double variation = Math.sin(currentLap * 0.15) * 0.5; // Much smaller variation - barely noticeable
            driver.setCurrentSpeed(baseSpeed - degradation + variation);
            
            // RPM: gradual change with subtle oscillation
            int baseRPM = 12500;
            int rpmChange = (int)(easeProgression * 1500);
            int rpmVariation = (int)(Math.sin(currentLap * 0.1) * 80); // Much smaller variation
            driver.setCurrentRPM(baseRPM - rpmChange + rpmVariation);
            
            // Tire age: steady linear increase
            driver.setTireAge(Math.min(currentLap, 60)); // Caps at 60 laps
            
            // Gap: increases smoothly as race progresses
            if (driver.getPosition() == 1) {
                driver.setGapToLeader(0);
            } else {
                double baseGap = driver.getPosition() * 0.5;
                driver.setGapToLeader(baseGap + (easeProgression * driver.getPosition() * 1.5));
            }
        }
        
        updateTelemetryDisplay();
    }

    private void updateLapTimer() {
        // Calculate total elapsed time based on current lap
        int totalRaceSeconds = (int)(currentSession.getLapCount() * estimatedLapTime);
        int elapsedSeconds = (int)(currentLap * estimatedLapTime);
        
        // Cap at total race time
        elapsedSeconds = Math.min(elapsedSeconds, totalRaceSeconds);
        
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        
        // Calculate remaining time
        int remainingSeconds = totalRaceSeconds - elapsedSeconds;
        int remainingMins = remainingSeconds / 60;
        int remainingSecs = remainingSeconds % 60;
        
        // Update lap time display
        clockLabel.setText(String.format("LAP TIME: %02d:%02d", minutes, seconds));
    }

    private void startRaceProgressionTimer() {
        if (raceProgressTimer != null) {
            raceProgressTimer.stop();
        }
        
        lastUpdateTime = System.nanoTime();
        raceProgressTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!isRacePaused && now - lastUpdateTime >= UPDATE_INTERVAL) {
                    // Only advance if we haven't reached the end
                    if (currentLap < currentSession.getLapCount()) {
                        currentLap++;
                        raceProgressSlider.setValue(currentLap);
                        updateLapTimer();
                        updateDriverTelemetry();
                        updateLeaderboardFilter();
                    }
                    lastUpdateTime = now;
                }
            }
        };
        raceProgressTimer.start();
    }

    private void toggleRacePause() {
        isRacePaused = !isRacePaused;
        if (isRacePaused) {
            pausePlayButton.setText("▶ PLAY");
            pausePlayButton.setStyle("-fx-font-size: 11px; -fx-padding: 5 15 5 15; -fx-background-color: #00AA00; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-cursor: hand;");
            statusLabel.setText("STATUS: PAUSED ⏸");
        } else {
            pausePlayButton.setText("⏸ PAUSE");
            pausePlayButton.setStyle("-fx-font-size: 11px; -fx-padding: 5 15 5 15; -fx-background-color: #E10600; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-cursor: hand;");
            statusLabel.setText("STATUS: LIVE 🔴");
            lastUpdateTime = System.nanoTime(); // Reset timer to prevent sudden jump
        }
    }
    public void stop() {
        if (updateTimer != null) {
            updateTimer.stop();
        }
        if (raceProgressTimer != null) {
            raceProgressTimer.stop();
        }
    }
}
