package com.apexanalytics.f1dashboard.ui;

import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Label;
import javafx.geometry.Pos;

import com.apexanalytics.f1dashboard.model.RaceSession;

public class RaceSelectionLaunchpad {
    private BorderPane root;
    private GridPane raceGrid;
    private RaceSession selectedSession;
    private Runnable onRaceSelected;

    public RaceSelectionLaunchpad() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #15151E;");

        // Header
        VBox header = createHeader();
        root.setTop(header);

        // Main content with scrollable race cards
        ScrollPane scrollPane = new ScrollPane();
        raceGrid = new GridPane();
        raceGrid.setPadding(new Insets(20));
        raceGrid.setHgap(20);
        raceGrid.setVgap(20);
        raceGrid.setStyle("-fx-background-color: #15151E;");

        // Add race cards
        loadRaceSessions();

        scrollPane.setContent(raceGrid);
        scrollPane.setStyle("-fx-background-color: #15151E; -fx-control-inner-background: #15151E;");
        scrollPane.setFitToWidth(true);

        root.setCenter(scrollPane);

        // Footer
        VBox footer = createFooter();
        root.setBottom(footer);
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setPadding(new Insets(30, 20, 20, 20));
        header.setStyle("-fx-background-color: linear-gradient(to bottom, #1a1a24 0%, #15151E 100%); -fx-border-color: #E10600; -fx-border-width: 0 0 2 0;");
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("ApexAnalytics: F1 Strategic Command");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF; -fx-font-family: 'Titillium Web', Arial;");

        Label subtitle = new Label("Select a Premium Session to begin tactical analysis");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #B0B0B0; -fx-font-family: Arial;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createFooter() {
        VBox footer = new VBox();
        footer.setPadding(new Insets(15, 20, 15, 20));
        footer.setStyle("-fx-background-color: #0D0D14; -fx-border-color: #E10600; -fx-border-width: 2 0 0 0;");
        footer.setAlignment(Pos.CENTER_RIGHT);

        Label footer_text = new Label("Powered by OpenF1 API • Real-time race data analysis");
        footer_text.setStyle("-fx-font-size: 11px; -fx-text-fill: #707070;");

        footer.getChildren().add(footer_text);
        return footer;
    }

    private void loadRaceSessions() {
        // Create 5-7 premium race sessions
        RaceSession[] sessions = {
            createRaceSession("monza-2025", "Monza Grand Prix", "Italy", 5.580, 53),
            createRaceSession("silverstone-2025", "Silverstone Grand Prix", "UK", 5.891, 52),
            createRaceSession("monaco-2024", "Monaco Grand Prix", "Monaco", 3.337, 78),
            createRaceSession("spa-2025", "Spa-Francorchamps", "Belgium", 7.004, 44),
            createRaceSession("singapore-2024", "Singapore Grand Prix", "Singapore", 5.065, 61),
            createRaceSession("suzuka-2024", "Suzuka Circuit", "Japan", 5.807, 53),
            createRaceSession("austin-2024", "Circuit of Americas", "USA", 5.513, 56)
        };

        int col = 0, row = 0;
        for (RaceSession session : sessions) {
            RaceCard card = new RaceCard(session);
            card.setOnCardSelected(() -> {
                selectedSession = session;
                if (onRaceSelected != null) {
                    onRaceSelected.run();
                }
            });
            raceGrid.add(card.getCard(), col, row);
            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
    }

    public void setOnRaceSelected(Runnable callback) {
        this.onRaceSelected = callback;
    }

    public RaceSession getSelectedSession() {
        return selectedSession;
    }

    private RaceSession createRaceSession(String id, String name, String location, double circuitLength, int lapCount) {
        RaceSession session = new RaceSession(id, name, location, circuitLength, lapCount);
        session.setYear("2024-2025");
        session.setSessionStatus("Ready");
        return session;
    }

    public BorderPane getRoot() {
        return root;
    }
}
