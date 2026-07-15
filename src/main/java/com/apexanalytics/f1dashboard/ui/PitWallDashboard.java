package com.apexanalytics.f1dashboard.ui;

import javafx.scene.layout.BorderPane;

public class PitWallDashboard {
    private BorderPane root;

    public PitWallDashboard() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #15151E;");
    }

    public BorderPane getRoot() {
        return root;
    }
}
