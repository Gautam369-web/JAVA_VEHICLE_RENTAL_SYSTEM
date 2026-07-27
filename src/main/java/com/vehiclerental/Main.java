package com.vehiclerental;

import com.vehiclerental.ui.VehicleRentalApp;
import javafx.application.Application;

/**
 * Main entry point for the Vehicle Rental System
 */
public class Main extends Application {

    @Override
    public void start(javafx.stage.Stage primaryStage) throws Exception {
        // Launch the JavaFX app
        VehicleRentalApp app = new VehicleRentalApp();
        app.start(primaryStage);
    }

    public static void main(String[] args) {
        // Enable high DPI scaling
        System.setProperty("prism.allowhidpi", "true");
        System.setProperty("prism.text", "t2k");
        System.setProperty("javafx.allow_permit_dr", "true");

        // Launch JavaFX application
        Application.launch(VehicleRentalApp.class, args);
    }
}