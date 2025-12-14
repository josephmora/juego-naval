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
        // Depurar carga de imágenes
        System.out.println("=== DEPURACIÓN DE IMÁGENES ===");

        // Verificar ícono
        String iconPath = "/com/cvc/batalla_naval/images/barcoIcono.png";
        System.out.println("Ícono existe: " + (getClass().getResourceAsStream(iconPath) != null));

        // Verificar algunas imágenes de barcos
        String[] testPaths = {
                "/com/cvc/batalla_naval/images/portavion_H_I_D/1.png",
                "/com/cvc/batalla_naval/images/agua.png",
                "/com/cvc/batalla_naval/images/tocado.png"
        };

        for (String path : testPaths) {
            boolean exists = getClass().getResourceAsStream(path) != null;
            System.out.println(path + " existe: " + exists);
        }

        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/cvc/batalla_naval/view/main.fxml")));
        primaryStage.setTitle("Batalla Naval");
        primaryStage.setScene(new Scene(root, 600, 400));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
