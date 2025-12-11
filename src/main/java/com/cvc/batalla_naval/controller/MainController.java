package com.cvc.batalla_naval.controller;

import com.cvc.batalla_naval.Model.*;
import com.cvc.batalla_naval.exceptions.GameException;
import com.cvc.batalla_naval.persistence.GamePersistenceManager;
import com.cvc.batalla_naval.patterns.observer.GameEvent;
import com.cvc.batalla_naval.patterns.observer.GameObserver;
import com.cvc.batalla_naval.view.components.GameBoard;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Main controller for the application.
 * Follows MVC architecture and Observer pattern.
 */
public class MainController implements GameObserver {
    @FXML private BorderPane mainPane;
    @FXML private MenuBar menuBar;
    @FXML private VBox centerContainer;

    private GameModel gameModel;
    private GameBoard playerBoard;
    private GameBoard opponentBoard;
    private GamePersistenceManager persistenceManager;

    private Stage primaryStage;

    @FXML
    public void initialize() {
        try {
            // Initialize persistence manager
            persistenceManager = new GamePersistenceManager();

            // Check for saved game
            if (persistenceManager.savedGameExists()) {
                showLoadGameDialog();
            } else {
                showNewGameDialog();
            }

        } catch (Exception e) {
            showError("Error inicializando", e.getMessage());
        }
    }

    private void showNewGameDialog() {
        TextInputDialog dialog = new TextInputDialog("Jugador");
        dialog.setTitle("Nuevo Juego");
        dialog.setHeaderText("Ingresa tu nombre");
        dialog.setContentText("Nombre:");

        dialog.showAndWait().ifPresent(name -> {
            if (name != null && !name.trim().isEmpty()) {
                startNewGame(name.trim());
            } else {
                startNewGame("Jugador");
            }
        });
    }

    private void showLoadGameDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Juego Guardado Encontrado");
        alert.setHeaderText("¿Deseas continuar el juego guardado?");
        alert.setContentText("Se encontró un juego guardado desde: " +
                persistenceManager.getSaveFilePath());

        ButtonType continueButton = new ButtonType("Continuar");
        ButtonType newGameButton = new ButtonType("Nuevo Juego");
        ButtonType cancelButton = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(continueButton, newGameButton, cancelButton);

        alert.showAndWait().ifPresent(buttonType -> {
            if (buttonType == continueButton) {
                loadSavedGame();
            } else if (buttonType == newGameButton) {
                showNewGameDialog();
            }
        });
    }

    private void startNewGame(String playerName) {
        try {
            gameModel = new GameModel(playerName);
            gameModel.addObserver(this);

            // Load game view
            loadGameView();

        } catch (Exception e) {
            showError("Error starting new game", e.getMessage());
        }
    }

    private void loadSavedGame() {
        try {
            GameState savedState = persistenceManager.loadGame();
            gameModel = new GameModel(savedState.getHumanPlayer().getNickname());
            gameModel.loadGameState(savedState);
            gameModel.addObserver(this);

            loadGameView();

            showInfo("Juego Cargado", "El juego se cargó exitosamente desde el archivo guardado.");

        } catch (GameException e) {
            showError("Error loading game", e.getMessage());
            showNewGameDialog();
        }
    }

    private void loadGameView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GameView.fxml"));
            Parent gameView = loader.load();

            GameController gameController = loader.getController();
            gameController.setGameModel(gameModel);
            gameController.setMainController(this);

            mainPane.setCenter(gameView);

        } catch (IOException e) {
            showError("Error loading game view", e.getMessage());
        }
    }

    @FXML
    private void handleNewGame() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Nuevo Juego");
        confirm.setHeaderText("¿Estás seguro de comenzar un nuevo juego?");
        confirm.setContentText("El progreso actual se perderá si no está guardado.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                showNewGameDialog();
            }
        });
    }

    @FXML
    private void handleSaveGame() {
        try {
            if (gameModel != null) {
                GameState state = gameModel.getGameState();
                persistenceManager.saveGame(state);
                showInfo("Juego Guardado", "El juego se guardó exitosamente.");
            }
        } catch (GameException e) {
            showError("Error saving game", e.getMessage());
        }
    }

    @FXML
    private void handleLoadGame() {
        loadSavedGame();
    }

    @FXML
    private void handleExit() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Salir");
        confirm.setHeaderText("¿Estás seguro de salir del juego?");
        confirm.setContentText("El progreso no guardado se perderá.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Platform.exit();
            }
        });
    }

    @FXML
    private void handleShowHelp() {
        showHelpDialog();
    }

    @FXML
    private void handleShowOpponentBoard() {
        showOpponentBoardDialog();
    }

    @FXML
    private void handleShowStats() {
        showStatsDialog();
    }

    private void showHelpDialog() {
        Alert help = new Alert(Alert.AlertType.INFORMATION);
        help.setTitle("Ayuda - Batalla Naval");
        help.setHeaderText("Cómo Jugar Batalla Naval");
        help.setContentText(getHelpText());
        help.setGraphic(null);
        help.showAndWait();
    }

    private String getHelpText() {
        return """
            BATALLA NAVAL - REGLAS DEL JUEGO
            
            Objetivo:
            Ser el primero en hundir toda la flota del oponente.
            
            Flota de cada jugador:
            • 1 Portaaviones (4 casillas)
            • 2 Submarinos (3 casillas cada uno)
            • 3 Destructores (2 casillas cada uno)
            • 4 Fragatas (1 casilla cada uno)
            
            Términos:
            • Agua: Disparo fallido. Se marca con X azul.
            • Tocado: Barco alcanzado pero no hundido. Se marca en rojo.
            • Hundido: Barco completamente destruido. Se marca con X negra.
            
            Turnos:
            • Si aciertas, puedes disparar de nuevo.
            • Si fallas, es turno del oponente.
            
            Controles:
            • Click izquierdo: Seleccionar/Disparar
            • R: Rotar barco durante colocación
            • ESC: Cancelar colocación actual
            """;
    }

    private void showOpponentBoardDialog() {
        try {
            Stage dialog = new Stage();
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initOwner(primaryStage);
            dialog.setTitle("Tablero del Oponente (Vista de Prueba)");

            GameBoard opponentView = new GameBoard(true);
            opponentView.updateFromBoard(gameModel.getComputerPlayer().getBoard(), false);

            Scene scene = new Scene(opponentView, 500, 500);
            dialog.setScene(scene);
            dialog.show();

        } catch (Exception e) {
            showError("Error showing opponent board", e.getMessage());
        }
    }

    private void showStatsDialog() {
        try {
            // Load statistics from file
            var stats = persistenceManager.readPlayerStats();

            StringBuilder statsText = new StringBuilder("ESTADÍSTICAS DE JUGADORES\n\n");

            if (stats.isEmpty()) {
                statsText.append("No hay estadísticas registradas.");
            } else {
                for (String[] stat : stats) {
                    statsText.append(String.format(
                            "Jugador: %s | Puntaje: %s | Partidas: %s | Victorias: %s | Precisión: %s%%\n",
                            stat[0], stat[1], stat[2], stat[3], stat[4]
                    ));
                }
            }

            Alert statsDialog = new Alert(Alert.AlertType.INFORMATION);
            statsDialog.setTitle("Estadísticas");
            statsDialog.setHeaderText("Historial de Partidas");
            statsDialog.setContentText(statsText.toString());
            statsDialog.showAndWait();

        } catch (Exception e) {
            showError("Error loading statistics", e.getMessage());
        }
    }

    @Override
    public void update(GameEvent event) {
        Platform.runLater(() -> {
            switch (event.getType()) {
                case GAME_OVER:
                    handleGameOver();
                    break;
                case TURN_CHANGED:
                    updateTurnDisplay();
                    break;
                case ERROR_OCCURRED:
                    showError("Error en el juego", event.getData() != null ?
                            event.getData().toString() : "Error desconocido");
                    break;
            }
        });
    }

    private void handleGameOver() {
        boolean humanWon = gameModel.getComputerPlayer().getBoard().allShipsSunk();
        String message = humanWon ?
                "¡Felicidades! Has hundido toda la flota enemiga." :
                "¡Has perdido! La computadora hundió todos tus barcos.";

        // Save statistics
        try {
            Player human = gameModel.getHumanPlayer();
            persistenceManager.savePlayerStats(
                    human.getNickname(),
                    human.getScore(),
                    1, // games played
                    humanWon ? 1 : 0, // games won
                    human.getAccuracy()
            );
        } catch (Exception e) {
            System.err.println("Error saving stats: " + e.getMessage());
        }

        Alert gameOver = new Alert(Alert.AlertType.INFORMATION);
        gameOver.setTitle("Fin del Juego");
        gameOver.setHeaderText(humanWon ? "¡VICTORIA!" : "DERROTA");
        gameOver.setContentText(message + "\n\nPuntuación: " +
                gameModel.getHumanPlayer().getScore());

        gameOver.showAndWait().ifPresent(response -> {
            showNewGameDialog();
        });
    }

    private void updateTurnDisplay() {
        // This would update UI elements to show whose turn it is
        // Implementation depends on specific UI elements
    }

    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle(title);
            error.setHeaderText(null);
            error.setContentText(message);
            error.showAndWait();
        });
    }

    private void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle(title);
            info.setHeaderText(null);
            info.setContentText(message);
            info.showAndWait();
        });
    }

    // Setters
    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
}