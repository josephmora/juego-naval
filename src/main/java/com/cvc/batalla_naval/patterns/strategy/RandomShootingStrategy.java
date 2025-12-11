package com.cvc.batalla_naval.patterns.strategy;

import com.cvc.batalla_naval.Model.Board;
import com.cvc.batalla_naval.Model.Position;
import java.util.List;
import java.util.Random;

/**
 * Random shooting strategy for beginner AI.
 */
public class RandomShootingStrategy implements ShootingStrategy {
    private final Random random = new Random();

    @Override
    public Position calculateNextShot(Board board) {
        List<Position> availablePositions = board.getAvailablePositions();
        return availablePositions.get(random.nextInt(availablePositions.size()));
    }

    @Override
    public void recordShotResult(Position position, boolean hit) {
        // Random strategy doesn't learn from results
    }
}