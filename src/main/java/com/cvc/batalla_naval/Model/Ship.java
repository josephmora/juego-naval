package com.cvc.batalla_naval.Model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a ship in the game.
 * Implements Serializable for game state persistence.
 */
public class Ship implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ShipType type;
    private final Orientation orientation;
    private final List<Position> positions;
    private final List<Boolean> hitSegments;
    private boolean sunk;

    public Ship(ShipType type, Position startPosition, Orientation orientation) {
        this.type = type;
        this.orientation = orientation;
        this.positions = new ArrayList<>();
        this.hitSegments = new ArrayList<>();
        this.sunk = false;

        initializePositions(startPosition);
    }

    private void initializePositions(Position start) {
        int row = start.getRow();
        int column = start.getColumn();

        for (int i = 0; i < type.getSize(); i++) {
            Position pos;
            if (orientation == Orientation.HORIZONTAL) {
                pos = new Position(row, column + i);
            } else {
                pos = new Position(row + i, column);
            }
            positions.add(pos);
            hitSegments.add(false);
        }
    }

    /**
     * Checks if the ship occupies a specific position.
     */
    public boolean occupiesPosition(Position position) {
        return positions.contains(position);
    }

    /**
     * Registers a hit on the ship at the specified position.
     * Returns true if the ship is sunk after this hit.
     */
    public boolean hit(Position position) {
        int index = positions.indexOf(position);
        if (index != -1 && !hitSegments.get(index)) {
            hitSegments.set(index, true);

            // Check if all segments are hit
            sunk = hitSegments.stream().allMatch(hit -> hit);
            return true;
        }
        return false;
    }

    /**
     * Checks if the ship overlaps with another ship.
     */
    public boolean overlapsWith(Ship other) {
        for (Position pos : positions) {
            if (other.occupiesPosition(pos)) {
                return true;
            }
        }
        return false;
    }

    // Getters
    public ShipType getType() { return type; }
    public Orientation getOrientation() { return orientation; }
    public List<Position> getPositions() { return new ArrayList<>(positions); }
    public boolean isSunk() { return sunk; }
    public List<Position> getHitPositions() {
        List<Position> hits = new ArrayList<>();
        for (int i = 0; i < positions.size(); i++) {
            if (hitSegments.get(i)) {
                hits.add(positions.get(i));
            }
        }
        return hits;
    }
}