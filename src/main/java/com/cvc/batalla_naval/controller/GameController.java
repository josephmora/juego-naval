package com.cvc.batalla_naval.controller;

import com.cvc.batalla_naval.model.*;
import com.cvc.batalla_naval.util.FileManager;
import com.cvc.batalla_naval.util.GameTimer;
import com.cvc.batalla_naval.view.BoardCell;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class GameController implements GameModel.GameListener {
    @FXML private Label playerNameLabel;
    @FXML private Label scoreLabel;
    @FXML private Label turnLabel;
    @FXML private Label statusLabel;
    @FXML private GridPane playerBoard;
    @FXML private GridPane opponentBoard;
    @FXML private TextArea gameLog;

    private GameModel gameModel;
    private FileManager fileManager;
    private GameTimer gameTimer;
    private Map<Position, BoardCell> playerCells = new HashMap<>();
    private Map<Position, BoardCell> opponentCells = new HashMap<>();

    public void setGameModel(GameModel gameModel) {
        this.gameModel = gameModel;
        this.gameModel.addListener(this);
        this.fileManager = new FileManager();

        initializeUI();
        updateUI();

        gameTimer = new GameTimer();
        gameTimer.start();

        setupAutoSave();
    }

    private void initializeUI() {
        playerNameLabel.setText(gameModel.getHumanPlayer().getName());

        initializeBoard(playerBoard, playerCells, true);
        initializeBoard(opponentBoard, opponentCells, false);

        setupBoardClickHandlers();
        updatePlayerBoard();
    }

    private void initializeBoard(GridPane board, Map<Position, BoardCell> cells, boolean showShips) {
        board.getChildren().clear();
        cells.clear();

        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Position pos = new Position(x, y);
                BoardCell cell = new BoardCell();
                cells.put(pos, cell);
                board.add(cell, x, y);
            }
        }
    }

    private void setupBoardClickHandlers() {
        for (Map.Entry<Position, BoardCell> entry : opponentCells.entrySet()) {
            Position pos = entry.getKey();
            BoardCell cell = entry.getValue();

            cell.setOnMouseClicked(event -> {
                if (gameModel.isHumanTurn() && !gameModel.isGameOver()) {
                    handlePlayerShot(pos);
                }
            });
        }
    }

    private void handlePlayerShot(Position pos) {
        if (gameModel.getComputerPlayer().getBoard().hasBeenShot(pos)) {
            logMessage("¡Ya disparaste aquí!");
            return;
        }

        Board.ShotResult result = gameModel.humanShoot(pos);
        BoardCell cell = opponentCells.get(pos);

        updateCell(cell, result, pos);

        try {
            fileManager.saveGame(gameModel);
        } catch (IOException e) {
            logMessage("Error al guardar: " + e.getMessage());
        }

        updateUI();

        if (!gameModel.isHumanTurn() && !gameModel.isGameOver()) {
            scheduleComputerTurn();
        }
    }

    private void updateCell(BoardCell cell, Board.ShotResult result, Position pos) {
        Board board = gameModel.getComputerPlayer().getBoard();
        Ship ship = board.getShipAt(pos);

        if (ship != null) {
            cell.setShip(ship);
        }

        CellState state = board.getCellState(pos);
        cell.updateState(state);
    }

    private void scheduleComputerTurn() {
        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(event -> {
            gameModel.computerShoot();
            updatePlayerBoard();

            try {
                fileManager.saveGame(gameModel);
            } catch (IOException e) {
                logMessage("Error al guardar: " + e.getMessage());
            }

            updateUI();
        });
        pause.play();
    }

    private void updatePlayerBoard() {
        Board board = gameModel.getHumanPlayer().getBoard();

        for (Map.Entry<Position, BoardCell> entry : playerCells.entrySet()) {
            Position pos = entry.getKey();
            BoardCell cell = entry.getValue();

            Ship ship = board.getShipAt(pos);
            if (ship != null) {
                cell.setShip(ship);
            }

            CellState state = board.getCellState(pos);
            cell.updateState(state);
        }
    }

    private void updateUI() {
        Platform.runLater(() -> {
            scoreLabel.setText("Puntuación: " + gameModel.getHumanPlayer().getScore());
            turnLabel.setText(gameModel.isHumanTurn() ? "TU TURNO" : "TURNO DE LA COMPUTADORA");

            if (gameModel.isGameOver()) {
                statusLabel.setText("JUEGO TERMINADO");
            } else {
                statusLabel.setText("");
            }
        });
    }

    private void setupAutoSave() {
        PauseTransition autoSave = new PauseTransition(Duration.seconds(30));
        autoSave.setOnFinished(event -> {
            try {
                fileManager.saveGame(gameModel);
                logMessage("Juego guardado automáticamente");
            } catch (IOException e) {
                logMessage("Error en auto-guardado: " + e.getMessage());
            }
            autoSave.playFromStart();
        });
        autoSave.play();
    }

    private void logMessage(String message) {
        Platform.runLater(() -> {
            gameLog.appendText(message + "\n");
        });
    }

    @Override
    public void onGameEvent(String message) {
        logMessage(message);
    }

    @FXML
    private void handleSave() {
        try {
            fileManager.saveGame(gameModel);
            logMessage("Juego guardado exitosamente");
        } catch (IOException e) {
            logMessage("Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void handleShowOpponent() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Tablero del Oponente");
        alert.setHeaderText("Flota de la Computadora");

        StringBuilder boardText = new StringBuilder();
        Board board = gameModel.getComputerPlayer().getBoard();

        for (int y = 0; y < Board.SIZE; y++) {
            for (int x = 0; x < Board.SIZE; x++) {
                Position pos = new Position(x, y);
                if (board.getShipAt(pos) != null) {
                    boardText.append("S ");
                } else {
                    boardText.append(". ");
                }
            }
            boardText.append("\n");
        }

        alert.setContentText(boardText.toString());
        alert.showAndWait();
    }

    @FXML
    private void handleExit() {
        try {
            fileManager.saveGame(gameModel);
        } catch (IOException e) {
            // Ignorar error al salir
        }

        if (gameTimer != null) {
            gameTimer.stopTimer();
        }

        System.exit(0);
    }
}