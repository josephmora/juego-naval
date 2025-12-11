package com.cvc.batalla_naval.Model;

import java.io.Serializable;
import java.util.*;

/**
 * Represents the game board.
 * Implements Serializable for game state persistence.
 */
public class Board implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int SIZE = 10;

    private final CellState[][] cells;
    private final Map<Position, Ship> shipPositions;
    private final List<Ship> ships;
    private final Set<Position> shotsFired;

    public Board() {
        this.cells = new CellState[SIZE][SIZE];
        this.shipPositions = new HashMap<>();
        this.ships = new ArrayList<>();
        this.shotsFired = new HashSet<>();
        initializeBoard();
    }

    private void initializeBoard() {
        for (int row = 0; row < SIZE; row++) {
            Arrays.fill(cells[row], CellState.EMPTY);
        }
    }

    /**
     * Places a ship on the board.
     * @throws InvalidPlacementException if the ship cannot be placed
     */
    public void placeShip(Ship ship) throws InvalidPlacementException {
        // Check if all positions are valid
        for (Position pos : ship.getPositions()) {
            if (!isValidPosition(pos) || shipPositions.containsKey(pos)) {
                throw new InvalidPlacementException("Cannot place ship at position: " + pos);
            }
        }

        // Place the ship
        ships.add(ship);
        for (Position pos : ship.getPositions()) {
            shipPositions.put(pos, ship);
            cells[pos.getRow()][pos.getColumn()] = CellState.SHIP;
        }
    }

    /**
     * Fires a shot at the specified position.
     * Returns the result of the shot.
     */
    public ShotResult fireShot(Position position) throws InvalidShotException {
        if (!isValidPosition(position)) {
            throw new InvalidShotException("Invalid position: " + position);
        }

        if (shotsFired.contains(position)) {
            throw new InvalidShotException("Position already shot: " + position);
        }

        shotsFired.add(position);

        Ship ship = shipPositions.get(position);
        if (ship != null) {
            // Hit a ship
            boolean sunk = ship.hit(position);
            cells[position.getRow()][position.getColumn()] = CellState.HIT;

            if (sunk) {
                // Mark all positions of the sunk ship
                for (Position shipPos : ship.getPositions()) {
                    cells[shipPos.getRow()][shipPos.getColumn()] = CellState.SUNK;
                }
                return ShotResult.SUNK;
            }
            return ShotResult.HIT;
        } else {
            // Miss
            cells[position.getRow()][position.getColumn()] = CellState.MISS;
            return ShotResult.MISS;
        }
    }

    /**
     * Checks if all ships are sunk.
     */
    public boolean allShipsSunk() {
        return ships.stream().allMatch(Ship::isSunk);
    }

    /**
     * Gets the cell state at a specific position.
     */
    public CellState getCellState(Position position) {
        if (!isValidPosition(position)) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        return cells[position.getRow()][position.getColumn()];
    }

    /**
     * Gets all valid positions that haven't been shot yet.
     */
    public List<Position> getAvailablePositions() {
        List<Position> available = new ArrayList<>();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Position pos = new Position(row, col);
                if (!shotsFired.contains(pos)) {
                    available.add(pos);
                }
            }
        }
        return available;
    }

    private boolean isValidPosition(Position position) {
        return position.getRow() >= 0 && position.getRow() < SIZE &&
                position.getColumn() >= 0 && position.getColumn() < SIZE;
    }

    // Getters
    public List<Ship> getShips() { return new ArrayList<>(ships); }
    public int getRemainingShips() {
        return (int) ships.stream().filter(ship -> !ship.isSunk()).count();
    }
    public boolean hasBeenShot(Position position) {
        return shotsFired.contains(position);
    }

    /**
     * Enum for shot results.
     */
    public enum ShotResult {
        HIT, MISS, SUNK
    }
}





