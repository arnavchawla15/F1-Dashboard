package com.apexanalytics.f1dashboard.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.geometry.Pos;

import com.apexanalytics.f1dashboard.model.RaceSession;

public class RaceCard {
    private BorderPane card;
    private RaceSession session;
    private Runnable onCardSelected;

    public RaceCard(RaceSession session) {
        this.session = session;
        card = new BorderPane();
        card.setPrefSize(320, 220);
        card.setPadding(new Insets(0));
        card.setStyle("-fx-border-color: #E10600; -fx-border-width: 1; " +
                "-fx-background-color: linear-gradient(to bottom right, #1a1a24 0%, #0f0f18 100%); " +
                "-fx-effect: dropshadow(gaussian, rgba(225, 6, 0, 0.3), 15, 0, 0, 5);");

        // Header with circuit name
        VBox header = createCardHeader();
        card.setTop(header);

        // Body with stats
        VBox body = createCardBody();
        card.setCenter(body);

        // Footer with action
        VBox footer = createCardFooter();
        card.setBottom(footer);

        // Add hover effect
        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-border-color: #FF6B6B; -fx-border-width: 2; " +
                "-fx-background-color: linear-gradient(to bottom right, #25252f 0%, #1a1a24 100%); " +
                "-fx-effect: dropshadow(gaussian, rgba(225, 6, 0, 0.6), 20, 0, 0, 8);"));
        
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-border-color: #E10600; -fx-border-width: 1; " +
                "-fx-background-color: linear-gradient(to bottom right, #1a1a24 0%, #0f0f18 100%); " +
                "-fx-effect: dropshadow(gaussian, rgba(225, 6, 0, 0.3), 15, 0, 0, 5);"));

        // Add click handler
        card.setOnMouseClicked(e -> {
            if (onCardSelected != null) {
                onCardSelected.run();
            }
        });
    }

    public void setOnCardSelected(Runnable callback) {
        this.onCardSelected = callback;
    }

    private VBox createCardHeader() {
        VBox header = new VBox();
        header.setPadding(new Insets(15, 15, 10, 15));
        header.setStyle("-fx-border-color: #E10600; -fx-border-width: 0 0 1 0;");

        Label raceName = new Label(session.getRaceName());
        raceName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF; -fx-font-family: 'Titillium Web', Arial;");

        Label location = new Label(session.getLocation() + " • " + session.getYear());
        location.setStyle("-fx-font-size: 11px; -fx-text-fill: #E10600;");

        header.getChildren().addAll(raceName, location);
        return header;
    }

    private VBox createCardBody() {
        VBox body = new VBox();
        body.setPadding(new Insets(12, 15, 12, 15));
        body.setSpacing(10);

        // Circuit length stat
        HBox lengthBox = createStatRow("Circuit Length", session.getCircuitLength() + " km");
        
        // Lap count stat
        HBox lapBox = createStatRow("Race Laps", session.getLapCount() + "");
        
        // Status indicator
        HBox statusBox = createStatRow("Session Status", session.getSessionStatus());

        body.getChildren().addAll(lengthBox, lapBox, statusBox);
        return body;
    }

    private HBox createStatRow(String label, String value) {
        HBox row = new HBox();
        row.setSpacing(10);

        Label labelText = new Label(label);
        labelText.setStyle("-fx-font-size: 11px; -fx-text-fill: #B0B0B0;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Label valueText = new Label(value);
        valueText.setStyle("-fx-font-size: 11px; -fx-text-fill: #FFFFFF; -fx-font-weight: bold;");

        row.getChildren().addAll(labelText, spacer, valueText);
        return row;
    }

    private VBox createCardFooter() {
        VBox footer = new VBox();
        footer.setPadding(new Insets(10, 15, 10, 15));
        footer.setStyle("-fx-border-color: #E10600; -fx-border-width: 1 0 0 0;");
        footer.setAlignment(Pos.CENTER);

        Label actionLabel = new Label("► SELECT SESSION");
        actionLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #E10600; -fx-font-weight: bold;");

        footer.getChildren().add(actionLabel);
        footer.setCursor(javafx.scene.Cursor.HAND);
        
        return footer;
    }

    public BorderPane getCard() {
        return card;
    }

    public RaceSession getSession() {
        return session;
    }
}
