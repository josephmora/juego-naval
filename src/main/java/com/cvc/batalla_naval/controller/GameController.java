package com.cvc.batalla_naval.controller;

import com.cvc.batalla_naval.Model.*;
import com.cvc.batalla_naval.exceptions.InvalidShotException;
import com.cvc.batalla_naval.patterns.observer.GameEvent;
import com.cvc.batalla_naval.patterns.observer.GameObserver;
import com.cvc.batalla_naval.persistence.GamePersistenceManager;
import com.cvc.batalla_naval.view.components.GameBoard;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Controller for the main game view.
 * Handles gameplay, turns, and board interactions.
 */
public class GameController implements GameObserver {
    @FXML private VBox gameContainer;
    @FXML private HBox boardsContainer;
    @FXML private VBox playerBoardContainer;
    @FXML private VBox opponentBoardContainer;
    @FXML private Label playerNameLabel;
    @FXML private Label turnLabel;
    @FXML private Label scoreLabel;
    @FXML private Label shipsRemainingLabel;
    @FXML private Label opponentShipsLabel;
    @FXML private ProgressBar progressBar;
    @FXML private TextArea gameLog;

    private GameModel gameModel;
    private MainController mainController;
    private GameBoard playerBoard;
    private GameBoard opponentBoard;
    private GamePersistenceManager persistenceManager;

    private ScheduledExecutorService executorService;
    private boolean isPlacingShip;
    private ShipType currentShipType;
    private Orientation currentOrientation;

    @FXML
    public void initialize() {
        persistenceManager = new GamePersistenceManager();
        executorService = Executors.newSingleThreadScheduledExecutor();

        // Initialize game log
        gameLog.setEditable(false);
        gameLog.setWrapText(true);
    }

    public void setGameModel(GameModel gameModel) {
        this.gameModel = gameModel;
        this.gameModel.addObserver(this);

        initializeUI();
        updateUI();

        // Auto-save every 30 seconds
        executorService.scheduleAtFixedRate(this::autoSaveGame, 30, 30, TimeUnit.SECONDS);
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    private void initializeUI() {
        // Create player board (shows ships)
        playerBoard = new GameBoard(true);
        playerBoardContainer.getChildren().add(playerBoard);

        // Create opponent board (hides ships)
        opponentBoard = new GameBoard(false);
        opponentBoardContainer.getChildren().add(opponentBoard);

        // Set up board click handlers
        setupBoardHandlers();

        // Update labels
        playerNameLabel.setText(gameModel.getHumanPlayer().getNickname());

        // Log game start
        logMessage("=== NUEVA PARTIDA INICIADA ===");
        logMessage("Jugador: " + gameModel.getHumanPlayer().getNickname());
    }

    private void setupBoardHandlers() {
        // Player board click handler (for ship placement during setup)
        setupPlayerBoardClickHandler();

        // Opponent board click handler (for shooting during battle)
        setupOpponentBoardClickHandler();
    }

    private void setupPlayerBoardClickHandler() {
        // During ship placement phase, handle clicks on player board
        // Implementation depends on specific ship placement UI
    }

    private void setupOpponentBoardClickHandler() {
        // Set up click handler for opponent board cells
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                Position pos = new Position(row, col);
                com.battleship.view.components.BoardCell cell = opponentBoard.getCellAt(pos);

                if (cell != null) {
                    cell.setOnMouseClicked(event -> {
                        if (gameModel.getCurrentPhase() == GameState.GamePhase.BATTLE &&
                                gameModel.isHumanTurn() && !gameModel.isGameOver()) {
                            handlePlayerShot(pos);
                        }
                    });
                }
            }
        }
    }

    private void handlePlayerShot(Position position) {
        try {
            // Check if position has already been shot
            if (gameModel.getComputerPlayer().getBoard().hasBeenShot(position)) {
                logMessage("¡Ya disparaste a esta posición!");
                return;
            }

            // Fire shot
            Board.ShotResult result = gameModel.humanFireShot(position);

            // Update boards
            updateBoards();

            // Log result
            String resultText = switch (result) {
                case HIT -> "¡TOCADO! Has golpeado un barco enemigo.";
                case MISS -> "Agua. Turno del oponente.";
                case SUNK -> "¡HUNDIDO! Has destruido un barco enemigo.";
            };

            logMessage("Disparo en " + position + ": " + resultText);

            // If miss, computer gets a turn
            if (result == Board.ShotResult.MISS) {
                scheduleComputerTurn();
            }

            // Update UI
            updateUI();

            // Auto-save after each shot
            autoSaveGame();

        } catch (InvalidShotException e) {
            logMessage("Error: " + e.getMessage());
        } catch (Exception e) {
            logMessage("Error inesperado: " + e.getMessage());
        }
    }

    private void scheduleComputerTurn() {
        // Schedule computer turn after a short delay
        executorService.schedule(() -> {
            Platform.runLater(this::executeComputerTurn);
        }, 1, TimeUnit.SECONDS);
    }

    private void executeComputerTurn() {
        try {
            Position computerShot = gameModel.computerFireShot();

            // Update boards
            updateBoards();

            // Log computer's shot
            CellState state = gameModel.getHumanPlayer().getBoard().getCellState(computerShot);
            String result = (state == CellState.HIT || state == CellState.SUNK) ?
                    "¡La computadora te ha golpeado!" : "La computadora disparó al agua.";

            logMessage("Computadora dispara en " + computerShot + ": " + result);

            // Update UI
            updateUI();

            // Auto-save
            autoSaveGame();

        } catch (Exception e) {
            logMessage("Error en turno de computadora: " + e.getMessage());
        }
    }

    private void updateBoards() {
        playerBoard.updateFromBoard(gameModel.getHumanPlayer().getBoard(), true);
        opponentBoard.updateFromBoard(gameModel.getComputerPlayer().getBoard(), false);
    }

    private void updateUI() {
        Platform.runLater(() -> {
            // Update score
            scoreLabel.setText(String.valueOf(gameModel.getHumanPlayer().getScore()));

            // Update ships remaining
            shipsRemainingLabel.setText(
                    gameModel.getHumanPlayer().getBoard().getRemainingShips() + "/10"
            );

            opponentShipsLabel.setText(
                    gameModel.getComputerPlayer().getBoard().getRemainingShips() + "/10"
            );

            // Update turn indicator
            if (gameModel.isGameOver()) {
                turnLabel.setText("FIN DEL JUEGO");
                turnLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else if (gameModel.isHumanTurn()) {
                turnLabel.setText("TU TURNO");
                turnLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            } else {
                turnLabel.setText("TURNO DE LA COMPUTADORA");
                turnLabel.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
            }

            // Update progress bar (ships sunk)
            double progress = (10 - gameModel.getComputerPlayer().getBoard().getRemainingShips()) / 10.0;
            progressBar.setProgress(progress);
        });
    }

    private void autoSaveGame() {
        if (gameModel != null) {
            persistenceManager.autoSave(gameModel.getGameState());
        }
    }

    private void logMessage(String message) {
        Platform.runLater(() -> {
            String timestamp = java.time.LocalTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
            );
            gameLog.appendText("[" + timestamp + "] " + message + "\n");

            // Auto-scroll to bottom
            gameLog.setScrollTop(Double.MAX_VALUE);
        });
    }

    @FXML
    private void handleRotateShip() {
        if (isPlacingShip && gameModel.getCurrentPhase() == GameState.GamePhase.SHIP_PLACEMENT) {
            currentOrientation = (currentOrientation == Orientation.HORIZONTAL) ?
                    Orientation.VERTICAL : Orientation.HORIZONTAL;
            logMessage("Orientación cambiada a: " +
                    (currentOrientation == Orientation.HORIZONTAL ? "Horizontal" : "Vertical"));

            // Update board highlights
            playerBoard.highlightValidPositions(currentShipType, currentOrientation);
        }
    }

    @FXML
    private void handleCancelPlacement() {
        if (isPlacingShip) {
            isPlacingShip = false;
            playerBoard.clearHighlights();
            logMessage("Colocación cancelada.");
        }
    }

    @FXML
    private void handleShowOpponentBoard() {
        if (mainController != null) {
            mainController.handleShowOpponentBoard();
        }
    }

    @FXML
    private void handleSaveGame() {
        if (mainController != null) {
            mainController.handleSaveGame();
        }
    }

    @Override
    public void update(GameEvent event) {
        Platform.runLater(() -> {
            switch (event.getType()) {
                case GAME_OVER:
                    logMessage("=== FIN DEL JUEGO ===");
                    updateUI();
                    break;

                case TURN_CHANGED:
                    logMessage("--- Cambio de turno ---");
                    updateUI();
                    break;

                case SHIP_SUNK:
                    logMessage("¡BARCO HUNDIDO! +500 puntos");
                    break;

                case ERROR_OCCURRED:
                    logMessage("ERROR: " + event.getData());
                    break;
            }
        });
    }

    @FXML
    public void cleanup() {
        // Clean up resources
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
            }
        }
    }
}