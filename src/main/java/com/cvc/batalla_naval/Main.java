package com.cvc.batalla_naval;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Main class that launches the Battleship game application.
 * This class extends JavaFX Application and serves as the entry point.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the main FXML file
            Parent root = FXMLLoader.load(getClass().getResource("/view/MainView.fxml"));

            // Create the scene
            Scene scene = new Scene(root, 1200, 800);

            // Set up the stage
            primaryStage.setTitle("Batalla Naval - JavaFX");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);

            // Set application icon
            primaryStage.getIcons().add(new Image(
                    getClass().getResourceAsStream("/images/barcoIcono.png")
            ));

            // Show the stage
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showErrorDialog("Error loading application", e.getMessage());
        }
    }

    private void showErrorDialog(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR
        );
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}