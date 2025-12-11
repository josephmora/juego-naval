package com.cvc.batalla_naval.patterns.factory;

import com.battleship.model.*;

/**
 * Factory interface for creating ships.
 * Follows the Factory Method pattern.
 */
public interface ShipFactory {
    Ship createShip(ShipType type, Position position, Orientation orientation);
}