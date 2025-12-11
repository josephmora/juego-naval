package com.cvc.batalla_naval.patterns.factory;

import com.cvc.batalla_naval.Model.*;

/**
 * Concrete implementation of ShipFactory.
 */
public class ConcreteShipFactory implements ShipFactory {

    @Override
    public Ship createShip(ShipType type, Position position, Orientation orientation) {
        return new Ship(type, position, orientation);
    }

    /**
     * Creates all ships for a player according to game rules.
     */
    public Ship[] createFleet(Position startPosition, Orientation orientation) {
        Ship[] fleet = new Ship[10];
        int index = 0;

        // 1 Aircraft Carrier (4 cells)
        fleet[index++] = createShip(ShipType.AIRCRAFT_CARRIER,
                startPosition, orientation);

        // 2 Submarines (3 cells each)
        fleet[index++] = createShip(ShipType.SUBMARINE,
                new Position(startPosition.getRow(), startPosition.getColumn() + 5), orientation);
        fleet[index++] = createShip(ShipType.SUBMARINE,
                new Position(startPosition.getRow() + 5, startPosition.getColumn()), orientation);

        // 3 Destroyers (2 cells each)
        for (int i = 0; i < 3; i++) {
            fleet[index++] = createShip(ShipType.DESTROYER,
                    new Position(startPosition.getRow() + i, startPosition.getColumn() + 2), orientation);
        }

        // 4 Frigates (1 cell each)
        for (int i = 0; i < 4; i++) {
            fleet[index++] = createShip(ShipType.FRIGATE,
                    new Position(startPosition.getRow() + 3, startPosition.getColumn() + i), orientation);
        }

        return fleet;
    }
}