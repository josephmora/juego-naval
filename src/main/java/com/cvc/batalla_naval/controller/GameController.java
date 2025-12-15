package com.cvc.batalla_naval.controller;

import com.cvc.batalla_naval.model.*;
import com.cvc.batalla_naval.util.FileManager;
import com.cvc.batalla_naval.util.GameTimer;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.util.Duration;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class GameController implements GameModel.GameListener {
    private static final int CELL_SIZE = 40;

    @FXML
    private Label playerNameLabel;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label turnLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private GridPane playerBoard;
    @FXML
    private GridPane opponentBoard;
    @FXML
    private TextArea gameLog;

    private GameModel gameModel;
    private FileManager fileManager;
    private GameTimer gameTimer;
    private Map<Position, StackPane> playerCells = new HashMap<>();
    private Map<Position, StackPane> opponentCells = new HashMap<>();

    public void setGameModel(GameModel gameModel) {
        this.gameModel = gameModel;
        this.gameModel.addListener(this);
        this.fileManager = new FileManager();

        System.out.println("DEBUG: Human ships: " +
                gameModel.getHumanPlayer().getBoard().getShips().size());
        System.out.println("DEBUG: Computer ships: " +
                gameModel.getComputerPlayer().getBoard().getShips().size());

        initializeUI();
        updateUI();

        gameTimer = new GameTimer();
        gameTimer.start();

        setupAutoSave();

        logMessage("Game started! You have " +
                gameModel.getHumanPlayer().getBoard().getShips().size() + " ships.");
        logMessage("Computer has " +
                gameModel.getComputerPlayer().getBoard().getShips().size() + " ships.");
    }

    private void initializeUI() {
        playerNameLabel.setText(gameModel.getHumanPlayer().getName());

        showShipDebugInfo();

        initializeBoard(playerBoard, playerCells, true, true);
        initializeBoard(opponentBoard, opponentCells, false, false);

        setupBoardClickHandlers();
    }

    private void showShipDebugInfo() {
        System.out.println("=== HUMAN SHIPS ===");
        for (Ship ship : gameModel.getHumanPlayer().getBoard().getShips()) {
            System.out.println("Type: " + ship.getType() +
                    ", Start: " + ship.getStart() +
                    ", Orientation: " + ship.getOrientation() +
                    ", Positions: " + ship.getAllPositions());
        }

        System.out.println("=== COMPUTER SHIPS ===");
        for (Ship ship : gameModel.getComputerPlayer().getBoard().getShips()) {
            System.out.println("Type: " + ship.getType() +
                    ", Start: " + ship.getStart() +
                    ", Orientation: " + ship.getOrientation() +
                    ", Positions: " + ship.getAllPositions());
        }
    }

    private void initializeBoard(GridPane board, Map<Position, StackPane> cells, boolean isHumanBoard,
            boolean showShips) {
        board.getChildren().clear();

        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Position pos = new Position(x, y);
                StackPane cell = createCell(pos, isHumanBoard, showShips);
                cells.put(pos, cell);
                board.add(cell, x, y);
            }
        }
    }

    private StackPane createCell(Position pos, boolean isHumanBoard, boolean showShips) {
        StackPane cell = new StackPane();
        cell.setPrefSize(CELL_SIZE, CELL_SIZE);
        // fondo de agua
        Rectangle background = new Rectangle(CELL_SIZE, CELL_SIZE);
        background.setFill(Color.LIGHTBLUE);
        background.setStroke(Color.BLUE);
        background.setStrokeWidth(1);

        cell.getChildren().add(background);
        // si es el tablero del jugador y hay un barco, mostrarlo. porfavor porfavor
        // porfavor por
        if (showShips) {
            Ship ship = null;
            if (isHumanBoard) {
                ship = gameModel.getHumanPlayer().getBoard().getShipAt(pos);
            } else {
                ship = gameModel.getComputerPlayer().getBoard().getShipAt(pos);
            }

            if (ship != null) {
                drawShipSegment(cell, ship, pos);
            }
        }

        return cell;
    }

    private void drawShipSegment(StackPane cell, Ship ship, Position pos) {
        // Find which segment this position represents
        int segmentIndex = -1;
        java.util.List<Position> positions = ship.getAllPositions();
        for (int i = 0; i < positions.size(); i++) {
            if (positions.get(i).equals(pos)) {
                segmentIndex = i;
                break;
            }
        }

        if (segmentIndex >= 0) {
            String imagePath = ship.getImagePathForSegment(segmentIndex);
            try {
                Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream(imagePath)));
                if (image.isError()) {
                    throw new Exception("Image load error");
                }
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(CELL_SIZE);
                imageView.setFitHeight(CELL_SIZE);
                cell.getChildren().add(imageView);

                System.out.println("Loaded ship image: " + imagePath);
            } catch (Exception e) {
                // Fallback: dibuja un rectángulo de color
                System.err.println("Failed to load image: " + imagePath + ", using fallback");
                Rectangle segment = new Rectangle(CELL_SIZE, CELL_SIZE);
                segment.setFill(ship.isHitAt(pos) ? Color.ORANGE : Color.GRAY);
                segment.setOpacity(0.7);
                cell.getChildren().add(segment);
            }

            // Si el segmento está golpeado, añade un marcador
            if (ship.isHitAt(pos)) {
                Circle hitMarker = new Circle(CELL_SIZE / 4, Color.RED);
                hitMarker.setOpacity(0.7);
                cell.getChildren().add(hitMarker);
            }
        }
    }

    private void setupBoardClickHandlers() {
        for (Map.Entry<Position, StackPane> entry : opponentCells.entrySet()) {
            Position pos = entry.getKey();
            StackPane cell = entry.getValue();

            cell.setOnMouseClicked(event -> {
                if (gameModel.isHumanTurn() && !gameModel.isGameOver()) {
                    handlePlayerShot(pos);
                }
            });
        }
    }

    private void handlePlayerShot(Position pos) {
        if (gameModel.getComputerPlayer().getBoard().hasBeenShot(pos)) {
            logMessage("Already shot here!");
            return;
        }

        Board.ShotResult result = gameModel.humanShoot(pos);

        updateOpponentCell(pos, result);

        try {
            fileManager.saveGame(gameModel);
        } catch (IOException e) {
            logMessage("Save error: " + e.getMessage());
        }
    }

    private void updateOpponentCell(Position pos, Board.ShotResult result) {
        StackPane cell = opponentCells.get(pos);

        switch (result) {
            case HIT:
                addHitMarker(cell);
                break;
            case MISS:
                addMissMarker(cell);
                break;
            case SUNK:
                addSunkMarker(cell);
                // Mark all positions of the sunk ship
                Ship sunkShip = gameModel.getComputerPlayer().getBoard().getShipAt(pos);
                if (sunkShip != null) {
                    for (Position shipPos : sunkShip.getAllPositions()) {
                        StackPane shipCell = opponentCells.get(shipPos);
                        if (shipCell != null) {
                            addSunkMarker(shipCell);
                        }
                    }
                }
                break;
        }
    }

    private void addHitMarker(StackPane cell) {
        Circle hit = new Circle(CELL_SIZE / 3, Color.RED);
        hit.setOpacity(0.7);
        cell.getChildren().add(hit);
        logMessage("HIT!");
    }

    private void addMissMarker(StackPane cell) {
        Circle miss = new Circle(CELL_SIZE / 4, Color.WHITE);
        miss.setOpacity(0.7);
        cell.getChildren().add(miss);
        logMessage("MISS");
    }

    private void addSunkMarker(StackPane cell) {
        // Add a red X over the cell
        Line line1 = new Line(5, 5, CELL_SIZE - 5, CELL_SIZE - 5);
        Line line2 = new Line(CELL_SIZE - 5, 5, 5, CELL_SIZE - 5);
        line1.setStroke(Color.DARKRED);
        line1.setStrokeWidth(3);
        line2.setStroke(Color.DARKRED);
        line2.setStrokeWidth(3);

        cell.getChildren().addAll(line1, line2);
    }

    private void updateUI() {
        scoreLabel.setText("Score: " + gameModel.getHumanPlayer().getScore());
        turnLabel.setText(gameModel.isHumanTurn() ? "YOUR TURN" : "COMPUTER'S TURN");
        turnLabel.setTextFill(gameModel.isHumanTurn() ? javafx.scene.paint.Color.GREEN : javafx.scene.paint.Color.RED);

        updatePlayerBoard();
    }

    private void updatePlayerBoard() {
        Board board = gameModel.getHumanPlayer().getBoard();

        for (Map.Entry<Position, StackPane> entry : playerCells.entrySet()) {
            Position pos = entry.getKey();
            StackPane cell = entry.getValue();

            if (board.hasBeenShot(pos)) {
                Ship ship = board.getShipAt(pos);
                if (ship != null) {
                    // Add hit marker to existing ship
                    Circle hitMarker = new Circle(CELL_SIZE / 3, Color.RED);
                    hitMarker.setOpacity(0.7);
                    cell.getChildren().add(hitMarker);
                } else {
                    // Add miss marker
                    Circle missMarker = new Circle(CELL_SIZE / 4, Color.WHITE);
                    missMarker.setOpacity(0.7);
                    cell.getChildren().add(missMarker);
                }
            }
        }
    }

    private void setupAutoSave() {
        PauseTransition autoSave = new PauseTransition(Duration.seconds(30));
        autoSave.setOnFinished(event -> {
            try {
                fileManager.saveGame(gameModel);
                logMessage("Game auto-saved");
            } catch (IOException e) {
                logMessage("Auto-save error: " + e.getMessage());
            }
            autoSave.playFromStart();
        });
        autoSave.play();
    }

    private void logMessage(String message) {
        gameLog.appendText(message + "\n");
    }

    @Override
    public void onGameEvent(String message) {
        javafx.application.Platform.runLater(() -> {
            logMessage(message);
            updateUI();

            if (!gameModel.isHumanTurn() && !gameModel.isGameOver()) {
                PauseTransition pause = new PauseTransition(Duration.seconds(1));
                pause.setOnFinished(e -> gameModel.computerShoot());
                pause.play();
            }
        });
    }

    @FXML
    private void handleSave() {
        try {
            fileManager.saveGame(gameModel);
            logMessage("Game saved successfully");
        } catch (IOException e) {
            logMessage("Save error: " + e.getMessage());
        }
    }

    @FXML
    private void handleShowOpponent() {
        // Show opponent's board (for debugging)
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Opponent Board");
        alert.setHeaderText("Computer's Fleet");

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
            // Ignore exit error
        }

        if (gameTimer != null) {
            gameTimer.stopTimer();
        }

        System.exit(0);
    }
}