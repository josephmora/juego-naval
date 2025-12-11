package com.cvc.batalla_naval.patterns.strategy;

import com.cvc.batalla_naval.Model.Board;
import com.cvc.batalla_naval.Model.Position;
import java.util.*;

/**
 * Smart shooting strategy with hunt/target algorithm.
 */
public class SmartShootingStrategy implements ShootingStrategy {
    private final Random random = new Random();
    private Position lastHit;
    private boolean inHuntMode;
    private final List<Position> pendingTargets;

    public SmartShootingStrategy() {
        this.pendingTargets = new ArrayList<>();
        this.inHuntMode = false;
    }

    @Override
    public Position calculateNextShot(Board board) {
        // If we have pending targets, shoot at them first
        if (!pendingTargets.isEmpty()) {
            return pendingTargets.remove(0);
        }

        // If in hunt mode and we have a last hit, look for adjacent positions
        if (inHuntMode && lastHit != null) {
            Position smartShot = findAdjacentTarget(board);
            if (smartShot != null) {
                return smartShot;
            }
        }

        // Otherwise, shoot randomly
        List<Position> availablePositions = board.getAvailablePositions();
        return availablePositions.get(random.nextInt(availablePositions.size()));
    }

    private Position findAdjacentTarget(Board board) {
        // Check four directions around last hit
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        List<Position> candidates = new ArrayList<>();

        for (int[] dir : directions) {
            int newRow = lastHit.getRow() + dir[0];
            int newCol = lastHit.getColumn() + dir[1];

            if (isValidPosition(newRow, newCol)) {
                Position candidate = new Position(newRow, newCol);
                if (!board.hasBeenShot(candidate)) {
                    candidates.add(candidate);
                }
            }
        }

        if (!candidates.isEmpty()) {
            // Prioritize positions that haven't been shot
            return candidates.get(random.nextInt(candidates.size()));
        }

        return null;
    }

    private boolean isValidPosition(int row, int col) {
        return row >= 0 && row < Board.SIZE && col >= 0 && col < Board.SIZE;
    }

    @Override
    public void recordShotResult(Position position, boolean hit) {
        if (hit) {
            lastHit = position;
            inHuntMode = true;

            // Add adjacent positions to pending targets
            addAdjacentTargets(position);
        } else if (pendingTargets.isEmpty()) {
            inHuntMode = false;
            lastHit = null;
        }
    }

    private void addAdjacentTargets(Position position) {
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int[] dir : directions) {
            int newRow = position.getRow() + dir[0];
            int newCol = position.getColumn() + dir[1];

            if (isValidPosition(newRow, newCol)) {
                pendingTargets.add(new Position(newRow, newCol));
            }
        }
    }
}