package com.cvc.batalla_naval.test;

import com.cvc.batalla_naval.Model.*;
import com.cvc.batalla_naval.exceptions.InvalidPlacementException;
import com.cvc.batalla_naval.exceptions.InvalidShotException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void testPlaceValidShip() {
        try {
            Ship ship = new Ship(ShipType.FRIGATE, new Position(0, 0), Orientation.HORIZONTAL);
            board.placeShip(ship);
            assertEquals(1, board.getShips().size());
        } catch (InvalidPlacementException e) {
            fail("Should not throw exception for valid placement");
        }
    }

    @Test
    void testPlaceShipOutOfBounds() {
        Ship ship = new Ship(ShipType.AIRCRAFT_CARRIER, new Position(8, 8), Orientation.HORIZONTAL);
        assertThrows(InvalidPlacementException.class, () -> board.placeShip(ship));
    }

    @Test
    void testFireShotHit() throws InvalidPlacementException, InvalidShotException {
        Ship ship = new Ship(ShipType.FRIGATE, new Position(0, 0), Orientation.HORIZONTAL);
        board.placeShip(ship);

        Board.ShotResult result = board.fireShot(new Position(0, 0));
        assertEquals(Board.ShotResult.SUNK, result);
    }

    @Test
    void testFireShotMiss() throws InvalidShotException {
        Board.ShotResult result = board.fireShot(new Position(0, 0));
        assertEquals(Board.ShotResult.MISS, result);
    }

    @Test
    void testFireShotTwiceSamePosition() throws InvalidShotException {
        board.fireShot(new Position(0, 0));
        assertThrows(InvalidShotException.class, () -> board.fireShot(new Position(0, 0)));
    }

    @Test
    void testAllShipsSunk() throws InvalidPlacementException, InvalidShotException {
        Ship ship = new Ship(ShipType.FRIGATE, new Position(0, 0), Orientation.HORIZONTAL);
        board.placeShip(ship);

        board.fireShot(new Position(0, 0));
        assertTrue(board.allShipsSunk());
    }
}