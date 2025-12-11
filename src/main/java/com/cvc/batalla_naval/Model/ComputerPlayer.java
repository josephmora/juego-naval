package com.cvc.batalla_naval.Model;

import java.util.List;
import java.util.Random;

/**
 * Represents the computer player with AI capabilities.
 */
public class ComputerPlayer extends Player {
    private final Random random;
    private Position lastHit;
    private boolean huntingMode;

    public ComputerPlayer() {
        super("Computadora");
        this.random = new Random();
        this.huntingMode = false;
    }

    /**
     * Generates a random position for ship placement.
     */
    public Position generateRandomPosition() {
        int row = random.nextInt(Board.SIZE);
        int column = random.nextInt(Board.SIZE);
        return new Position(row, column);
    }

    /**
     * Generates a random orientation.
     */
    public Orientation generateRandomOrientation() {
        return random.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
    }

    /**
     * AI algorithm to calculate the next shot.
     */
    public Position calculateNextShot(Board enemyBoard) {
        List<Position> availablePositions = enemyBoard.getAvailablePositions();

        if (huntingMode && lastHit != null) {
            // Try positions around the last hit
            Position smartShot = getSmartShot(availablePositions);
            if (smartShot != null) {
                return smartShot;
            }
        }

        // Random shot
        return availablePositions.get(random.nextInt(availablePositions.size()));
    }

    private Position getSmartShot(List<Position> availablePositions) {
        // Check adjacent positions (up, down, left, right)
        Position[] adjacent = {
                new Position(lastHit.getRow() - 1, lastHit.getColumn()),
                new Position(lastHit.getRow() + 1, lastHit.getColumn()),
                new Position(lastHit.getRow(), lastHit.getColumn() - 1),
                new Position(lastHit.getRow(), lastHit.getColumn() + 1)
        };

        for (Position pos : adjacent) {
            if (isValidPosition(pos) && availablePositions.contains(pos)) {
                return pos;
            }
        }
        return null;
    }

    private boolean isValidPosition(Position position) {
        return position.getRow() >= 0 && position.getRow() < Board.SIZE &&
                position.getColumn() >= 0 && position.getColumn() < Board.SIZE;
    }

    public void setLastHit(Position hit) {
        this.lastHit = hit;
        this.huntingMode = true;
    }

    public void resetHuntingMode() {
        this.huntingMode = false;
        this.lastHit = null;
    }
}