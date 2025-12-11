package com.cvc.batalla_naval.test;

import com.cvc.batalla_naval.Model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShipTest {

    @Test
    void testShipCreation() {
        Ship ship = new Ship(ShipType.AIRCRAFT_CARRIER, new Position(0, 0), Orientation.HORIZONTAL);
        assertEquals(ShipType.AIRCRAFT_CARRIER, ship.getType());
        assertEquals(4, ship.getPositions().size());
        assertFalse(ship.isSunk());
    }

    @Test
    void testShipOccupiesPosition() {
        Ship ship = new Ship(ShipType.DESTROYER, new Position(2, 2), Orientation.HORIZONTAL);
        assertTrue(ship.occupiesPosition(new Position(2, 2)));
        assertTrue(ship.occupiesPosition(new Position(2, 3)));
        assertFalse(ship.occupiesPosition(new Position(2, 4)));
    }

    @Test
    void testShipHit() {
        Ship ship = new Ship(ShipType.DESTROYER, new Position(0, 0), Orientation.HORIZONTAL);
        assertTrue(ship.hit(new Position(0, 0)));
        assertFalse(ship.isSunk()); // Only 1 of 2 segments hit

        assertTrue(ship.hit(new Position(0, 1)));
        assertTrue(ship.isSunk()); // All segments hit
    }

    @Test
    void testShipOverlap() {
        Ship ship1 = new Ship(ShipType.DESTROYER, new Position(0, 0), Orientation.HORIZONTAL);
        Ship ship2 = new Ship(ShipType.DESTROYER, new Position(0, 0), Orientation.VERTICAL);
        assertTrue(ship1.overlapsWith(ship2));

        Ship ship3 = new Ship(ShipType.DESTROYER, new Position(5, 5), Orientation.HORIZONTAL);
        assertFalse(ship1.overlapsWith(ship3));
    }
}