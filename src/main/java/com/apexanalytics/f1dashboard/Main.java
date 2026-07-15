package com.apexanalytics.f1dashboard;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.apexanalytics.f1dashboard.controller.DashboardController;
import com.apexanalytics.f1dashboard.ui.RaceSelectionLaunchpad;

public class Main extends Application {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private Stage primaryStage;
    private Scene launchpadScene;
    private Scene dashboardScene;

    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Starting ApexAnalytics: F1 Strategic Command");

            this.primaryStage = primaryStage;
            
            // Set application title and icon
            primaryStage.setTitle("ApexAnalytics: F1 Strategic Command");
            primaryStage.setWidth(1400);
            primaryStage.setHeight(900);
            primaryStage.setMinWidth(1024);
            primaryStage.setMinHeight(768);

            // Load application icon
            try {
                String iconResource = getClass().getResource("/images/f1-icon.png").toExternalForm();
                primaryStage.getIcons().add(new Image(iconResource));
            } catch (Exception e) {
                logger.warn("Could not load application icon: {}", e.getMessage());
            }

            // Create and display the Race Selection Launchpad
            RaceSelectionLaunchpad launchpad = new RaceSelectionLaunchpad();
            launchpadScene = new Scene(launchpad.getRoot(), 1400, 900);

            // Handle race selection
            launchpad.setOnRaceSelected(() -> {
                showDashboard(launchpad.getSelectedSession());
            });

            // Load CSS stylesheet
            try {
                String css = getClass().getResource("/styles/f1-theme.css").toExternalForm();
                launchpadScene.getStylesheets().add(css);
            } catch (Exception e) {
                logger.warn("Could not load CSS stylesheet: {}", e.getMessage());
            }

            primaryStage.setScene(launchpadScene);
            primaryStage.show();

            logger.info("Application started successfully");
        } catch (Exception e) {
            logger.error("Error starting application", e);
            e.printStackTrace();
        }
    }

    private void showDashboard(com.apexanalytics.f1dashboard.model.RaceSession session) {
        try {
            logger.info("Switching to dashboard for: {}", session.getRaceName());
            
            DashboardController controller = new DashboardController(session);
            dashboardScene = new Scene(controller.createDashboard(), 1400, 900);
            
            // Load CSS stylesheet
            try {
                String css = getClass().getResource("/styles/f1-theme.css").toExternalForm();
                dashboardScene.getStylesheets().add(css);
            } catch (Exception e) {
                logger.warn("Could not load CSS stylesheet: {}", e.getMessage());
            }
            
            primaryStage.setScene(dashboardScene);
            logger.info("Dashboard displayed successfully");
        } catch (Exception e) {
            logger.error("Error showing dashboard", e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
