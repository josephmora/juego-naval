package com.cvc.batalla_naval.patterns.strategy;

import com.cvc.batalla_naval.Model.Board;
import com.cvc.batalla_naval.Model.Position;

/**
 * Strategy interface for different shooting algorithms.
 * Follows the Strategy pattern.
 */
public interface ShootingStrategy {
    Position calculateNextShot(Board board);
    void recordShotResult(Position position, boolean hit);
}