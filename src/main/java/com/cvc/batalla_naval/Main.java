package com.cvc.batalla_naval;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/cvc/batalla_naval/view/main.fxml")));
        primaryStage.setTitle("Batalla Naval");
        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/cvc/batalla_naval/images/barcoIcono.png"))));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}