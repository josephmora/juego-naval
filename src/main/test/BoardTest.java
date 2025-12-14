package com.cvc.batalla_naval.test;

import com.cvc.batalla_naval.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {
    private Board board;

    @BeforeEach
    public void setUp() {
        board = new Board();
    }

    @Test
    public void testPlaceValidShip() {
        Ship ship = new Ship(Ship.Type.FRIGATE, new Position(0, 0), Ship.Orientation.HORIZONTAL);
        boolean placed = board.placeShip(ship);
        assertTrue(placed);
    }

    @Test
    public void testPlaceShipOutOfBounds() {
        Ship ship = new Ship(Ship.Type.AIRCRAFT_CARRIER, new Position(8, 0), Ship.Orientation.HORIZONTAL);
        boolean placed = board.placeShip(ship);
        assertFalse(placed);
    }

    @Test
    public void testPlaceShipOverlap() {
        Ship ship1 = new Ship(Ship.Type.DESTRUCTOR, new Position(0, 0), Ship.Orientation.HORIZONTAL);
        board.placeShip(ship1);

        Ship ship2 = new Ship(Ship.Type.FRAGATA, new Position(0, 0), Ship.Orientation.VERTICAL);
        boolean placed = board.placeShip(ship2);

        assertFalse(placed);
    }

    @Test
    public void testShootMiss() {
        Board.ShotResult result = board.shoot(new Position(0, 0));

        assertEquals(Board.ShotResult.MISS, result);
        assertTrue(board.hasBeenShot(new Position(0, 0)));
    }

    @Test
    public void testShootHit() {
        Ship ship = new Ship(Ship.Type.FRIGATE, new Position(0, 0), Ship.Orientation.HORIZONTAL);
        board.placeShip(ship);

        Board.ShotResult result = board.shoot(new Position(0, 0));
        assertEquals(Board.ShotResult.HIT, result);
    }

    @Test
    public void testAllShipsSunk() {
        assertFalse(board.allShipsSunk());

        Ship ship = new Ship(Ship.Type.FRAGATA, new Position(0, 0), Ship.Orientation.HORIZONTAL);
        board.placeShip(ship);
        board.shoot(new Position(0, 0));

        assertTrue(board.allShipsSunk());
    }
}