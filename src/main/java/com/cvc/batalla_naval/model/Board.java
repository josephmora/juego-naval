package com.cvc.batalla_naval.model;

import java.io.Serializable;
import java.util.*;

/**
 * Represents the game board for Battleship.
 * Manages ship placement, shots, and game state.
 * Implements Serializable for game saving.
 */
public class Board implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int SIZE = 10;

    private final List<Ship> ships;
    private final Set<Position> shots;
    private final Map<Position, Ship> positionToShip;

    /**
     * Enum representing the result of a shot.
     */
    public enum ShotResult {
        HIT,       // Ship was hit but not sunk
        MISS,      // Shot missed (water)
        SUNK,      // Ship was sunk
        ALREADY_SHOT // Position was already shot
    }

    /**
     * Constructs a new empty board.
     */
    public Board() {
        this.ships = new ArrayList<>();
        this.shots = new HashSet<>();
        this.positionToShip = new HashMap<>();
    }

    /**
     * Places a ship on the board.
     *
     * @param ship The ship to place
     * @return true if the ship was placed successfully, false otherwise
     */
    public boolean placeShip(Ship ship) {
        // Check if all positions are within board boundaries
        for (Position pos : ship.getAllPositions()) {
            if (pos.getX() < 0 || pos.getX() >= SIZE ||
                    pos.getY() < 0 || pos.getY() >= SIZE) {
                return false;
            }
        }

        // Check for overlaps with existing ships
        for (Position pos : ship.getAllPositions()) {
            if (positionToShip.containsKey(pos)) {
                return false;
            }
        }

        // Place the ship
        ships.add(ship);
        for (Position pos : ship.getAllPositions()) {
            positionToShip.put(pos, ship);
        }

        return true;
    }

    /**
     * Fires a shot at the specified position.
     *
     * @param pos The position to shoot at
     * @return The result of the shot
     */
    public ShotResult shoot(Position pos) {
        // Check if position was already shot
        if (shots.contains(pos)) {
            return ShotResult.ALREADY_SHOT;
        }

        // Register the shot
        shots.add(pos);

        // Check if there's a ship at this position
        Ship ship = positionToShip.get(pos);
        if (ship != null) {
            // Hit the ship
            boolean wasHit = ship.hit(pos);

            // If ship was hit, check if it's now sunk
            if (wasHit && ship.isSunk()) {
                return ShotResult.SUNK;
            }
            return ShotResult.HIT;
        }

        // No ship at this position
        return ShotResult.MISS;
    }

    /**
     * Checks if all ships on the board are sunk.
     *
     * @return true if all ships are sunk, false otherwise
     */
    public boolean allShipsSunk() {
        for (Ship ship : ships) {
            if (!ship.isSunk()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Gets the ship at the specified position.
     *
     * @param pos The position to check
     * @return The ship at that position, or null if no ship
     */
    public Ship getShipAt(Position pos) {
        return positionToShip.get(pos);
    }

    /**
     * Checks if a position has already been shot at.
     *
     * @param pos The position to check
     * @return true if the position has been shot, false otherwise
     */
    public boolean hasBeenShot(Position pos) {
        return shots.contains(pos);
    }

    /**
     * Gets all ships on the board.
     *
     * @return Unmodifiable list of ships
     */
    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    /**
     * Gets all positions that have been shot at.
     *
     * @return Unmodifiable set of shot positions
     */
    public Set<Position> getShots() {
        return Collections.unmodifiableSet(shots);
    }

    /**
     * Gets the number of remaining ships (not sunk).
     *
     * @return Count of ships that are not sunk
     */
    public int getRemainingShips() {
        int count = 0;
        for (Ship ship : ships) {
            if (!ship.isSunk()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Gets all positions that are valid for ship placement.
     * For random placement by computer.
     *
     * @param shipType Type of ship to place
     * @param orientation Orientation of the ship
     * @return List of valid starting positions
     */
    public List<Position> getValidPlacementPositions(Ship.Type shipType, Ship.Orientation orientation) {
        List<Position> validPositions = new ArrayList<>();

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Position start = new Position(x, y);
                Ship testShip = new Ship(shipType, start, orientation);

                if (canPlaceShip(testShip)) {
                    validPositions.add(start);
                }
            }
        }

        return validPositions;
    }

    /**
     * Checks if a ship can be placed without overlapping or going out of bounds.
     *
     * @param ship The ship to check
     * @return true if the ship can be placed, false otherwise
     */
    public boolean canPlaceShip(Ship ship) {
        // Check boundaries
        for (Position pos : ship.getAllPositions()) {
            if (pos.getX() < 0 || pos.getX() >= SIZE ||
                    pos.getY() < 0 || pos.getY() >= SIZE) {
                return false;
            }
        }

        // Check for overlaps
        for (Position pos : ship.getAllPositions()) {
            if (positionToShip.containsKey(pos)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Gets all positions that haven't been shot yet.
     * Useful for AI to choose targets.
     *
     * @return List of available positions
     */
    public List<Position> getAvailablePositions() {
        List<Position> available = new ArrayList<>();

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Position pos = new Position(x, y);
                if (!shots.contains(pos)) {
                    available.add(pos);
                }
            }
        }

        return available;
    }

    /**
     * Resets the board to its initial state (no ships, no shots).
     */
    public void reset() {
        ships.clear();
        shots.clear();
        positionToShip.clear();
    }

    /**
     * Creates a visual representation of the board.
     * For debugging and display purposes.
     *
     * @param showShips If true, shows ships (for player's own board)
     * @return String representation of the board
     */
    public String toString(boolean showShips) {
        StringBuilder sb = new StringBuilder();
        sb.append("   A B C D E F G H I J\n");

        for (int y = 0; y < SIZE; y++) {
            sb.append(String.format("%2d ", y + 1));

            for (int x = 0; x < SIZE; x++) {
                Position pos = new Position(x, y);

                if (shots.contains(pos)) {
                    Ship ship = positionToShip.get(pos);
                    if (ship != null) {
                        sb.append(ship.isSunk() ? "X " : ship.isHitAt(pos) ? "H " : "? ");
                    } else {
                        sb.append("~ "); // Miss
                    }
                } else if (showShips && positionToShip.containsKey(pos)) {
                    sb.append("S "); // Ship (not hit)
                } else {
                    sb.append(". "); // Empty water
                }
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    @Override
    public String toString() {
        return toString(false);
    }

    /**
     * Gets the total number of ships placed on the board.
     *
     * @return Total ship count
     */
    public int getTotalShips() {
        return ships.size();
    }

    /**
     * Gets the number of hits (successful shots on ships).
     *
     * @return Number of hits
     */


    /**
     * Gets the number of misses (shots on water).
     *
     * @return Number of misses
     */
    public int getMissCount() {
        int misses = 0;
        for (Position pos : shots) {
            if (positionToShip.get(pos) == null) {
                misses++;
            }
        }
        return misses;
    }

    /**
     * Calculates the accuracy of shots on this board.
     *
     * @return Accuracy percentage (0-100)
     */


    /**
     * Gets a map of positions to ship segments.
     * Useful for rendering the board.
     *
     * @return Map of position to ship
     */
    public Map<Position, Ship> getPositionToShipMap() {
        return Collections.unmodifiableMap(positionToShip);
    }

    /**
     * Checks if a position is valid (within board boundaries).
     *
     * @param pos The position to check
     * @return true if valid, false otherwise
     */
    public static boolean isValidPosition(Position pos) {
        return pos.getX() >= 0 && pos.getX() < SIZE &&
                pos.getY() >= 0 && pos.getY() < SIZE;
    }

    /**
     * Creates a deep copy of the board.
     * Useful for AI simulation.
     *
     * @return A new Board with the same state
     */
    public Board copy() {
        Board copy = new Board();

        // Copy ships (ships are immutable once placed)
        for (Ship ship : this.ships) {
            // Create new ship with same properties
            Ship newShip = new Ship(ship.getType(), ship.getStart(),
                    ship.getOrientation(), ship.getDirection());

            // Copy hit states
            List<Position> positions = ship.getAllPositions();
            for (int i = 0; i < positions.size(); i++) {
                if (ship.isHitAt(positions.get(i))) {
                    newShip.hit(positions.get(i));
                }
            }

            copy.placeShip(newShip);
        }

        // Copy shots
        copy.shots.addAll(this.shots);

        return copy;
    }

    /**
     * Gets all positions adjacent to a given position.
     * Useful for AI hunting logic.
     *
     * @param pos The center position
     * @return List of adjacent positions (up, down, left, right)
     */
    public static List<Position> getAdjacentPositions(Position pos) {
        List<Position> adjacent = new ArrayList<>();

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int[] dir : directions) {
            int newX = pos.getX() + dir[0];
            int newY = pos.getY() + dir[1];

            if (newX >= 0 && newX < SIZE && newY >= 0 && newY < SIZE) {
                adjacent.add(new Position(newX, newY));
            }
        }

        return adjacent;
    }

    /**
     * Gets the board state at a specific position for rendering.
     *
     * @param pos The position to check
     * @param showShips Whether to reveal ships
     * @return String representing the state: "empty", "ship", "hit", "miss", "sunk"
     */
    public String getCellState(Position pos, boolean showShips) {
        if (shots.contains(pos)) {
            Ship ship = positionToShip.get(pos);
            if (ship != null) {
                if (ship.isSunk()) {
                    return "sunk";
                }
                return ship.isHitAt(pos) ? "hit" : "ship";
            }
            return "miss";
        } else if (showShips && positionToShip.containsKey(pos)) {
            return "ship";
        }
        return "empty";
    }
}