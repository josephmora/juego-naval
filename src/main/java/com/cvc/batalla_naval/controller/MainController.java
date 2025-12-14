package com.cvc.batalla_naval.controller;

import com.cvc.batalla_naval.model.GameModel;
import com.cvc.batalla_naval.util.FileManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

public class MainController {
    @FXML private TextField playerNameField;
    @FXML private Button startButton;
    @FXML private Button loadButton;

    private FileManager fileManager;

    @FXML
    public void initialize() {
        fileManager = new FileManager();
    }

    @FXML
    private void handleStart() throws IOException {
        String playerName = playerNameField.getText().trim();
        if (playerName.isEmpty()) {
            playerName = "Jugador";
        }

        GameModel gameModel = new GameModel(playerName);
        fileManager.savePlayerData(playerName, 0, 0);

        openGameWindow(gameModel);
    }

    @FXML
    private void handleLoad() throws IOException, ClassNotFoundException {
        GameModel gameModel = fileManager.loadGame();

        if (gameModel != null) {
            openGameWindow(gameModel);
        } else {
            showAlert("No hay juego guardado", "No se encontró un juego guardado.");
        }
    }

    private void openGameWindow(GameModel gameModel) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cvc/batalla_naval/view/game.fxml"));
        Parent root = loader.load();

        GameController gameController = loader.getController();
        gameController.setGameModel(gameModel);

        Stage stage = (Stage) startButton.getScene().getWindow();
        stage.setScene(new Scene(root, 1000, 700));
        stage.setTitle("Batalla Naval - " + gameModel.getHumanPlayer().getName());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}