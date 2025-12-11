package com.cvc.batalla_naval.view.components;

import com.cvc.batalla_naval.Model.*;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a complete game board with cells.
 */
public class GameBoard extends GridPane {
    private static final int BOARD_SIZE = 10;

    private final BoardCell[][] cells;
    private final Map<Position, BoardCell> positionMap;
    private final boolean showShips; // For opponent board view

    public GameBoard(boolean showShips) {
        this.showShips = showShips;
        this.cells = new BoardCell[BOARD_SIZE][BOARD_SIZE];
        this.positionMap = new HashMap<>();

        initializeBoard();
    }

    private void initializeBoard() {
        setHgap(1);
        setVgap(1);
        setStyle("-fx-background-color: #1e3a8a; -fx-padding: 10;");

        // Add column labels (A-J)
        for (int col = 0; col < BOARD_SIZE; col++) {
            Text label = new Text(String.valueOf((char) ('A' + col)));
            label.setStyle("-fx-font-weight: bold; -fx-fill: white;");
            add(label, col + 1, 0);
        }

        // Add row labels (1-10)
        for (int row = 0; row < BOARD_SIZE; row++) {
            Text label = new Text(String.valueOf(row + 1));
            label.setStyle("-fx-font-weight: bold; -fx-fill: white;");
            add(label, 0, row + 1);
        }

        // Create cells
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                BoardCell cell = new BoardCell();
                cells[row][col] = cell;
                Position position = new Position(row, col);
                positionMap.put(position, cell);

                add(cell, col + 1, row + 1);
            }
        }
    }

    /**
     * Updates the board based on the game model board.
     */
    public void updateFromBoard(Board board, boolean isOwnBoard) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Position pos = new Position(row, col);
                CellState state = board.getCellState(pos);
                BoardCell cell = cells[row][col];

                // Determine if we should show ships
                Ship ship = getShipAtPosition(board, pos);
                ShipType shipType = (ship != null) ? ship.getType() : null;
                Orientation orientation = (ship != null) ? ship.getOrientation() : null;

                // Don't show ships on opponent board unless they're hit/sunk
                if (!showShips && !isOwnBoard && state == CellState.SHIP) {
                    cell.updateState(CellState.EMPTY, null, null);
                } else {
                    cell.updateState(state, shipType, orientation);
                }
            }
        }
    }

    private Ship getShipAtPosition(Board board, Position position) {
        for (Ship ship : board.getShips()) {
            if (ship.occupiesPosition(position)) {
                return ship;
            }
        }
        return null;
    }

    /**
     * Gets the cell at a specific position.
     */
    public BoardCell getCellAt(Position position) {
        return positionMap.get(position);
    }

    /**
     * Highlights valid positions for ship placement.
     */
    public void highlightValidPositions(ShipType shipType, Orientation orientation) {
        clearHighlights();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Position pos = new Position(row, col);
                if (isValidPlacement(pos, shipType, orientation)) {
                    BoardCell cell = cells[row][col];
                    cell.setStyle("-fx-border-color: #22c55e; -fx-border-width: 2;");
                }
            }
        }
    }

    private boolean isValidPlacement(Position start, ShipType shipType, Orientation orientation) {
        try {
            // Check if ship fits within board boundaries
            if (orientation == Orientation.HORIZONTAL) {
                if (start.getColumn() + shipType.getSize() > BOARD_SIZE) {
                    return false;
                }
            } else {
                if (start.getRow() + shipType.getSize() > BOARD_SIZE) {
                    return false;
                }
            }

            // Check for overlap with existing ships (simplified)
            // In real implementation, you'd check against actual placed ships
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Clears all highlights.
     */
    public void clearHighlights() {
        for (BoardCell[] row : cells) {
            for (BoardCell cell : row) {
                cell.setStyle("-fx-border-color: #1e3a8a; -fx-border-width: 0.5;");
            }
        }
    }

    /**
     * Shows all ships (for debug/view opponent board).
     */
    public void revealAllShips(Board board) {
        for (Ship ship : board.getShips()) {
            for (Position pos : ship.getPositions()) {
                BoardCell cell = getCellAt(pos);
                if (cell != null) {
                    cell.updateState(CellState.SHIP, ship.getType(), ship.getOrientation());
                }
            }
        }
    }
}