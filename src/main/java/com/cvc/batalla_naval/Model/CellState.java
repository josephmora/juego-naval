package com.cvc.batalla_naval.Model;

/**
 * Represents the state of a cell on the game board.
 */
public enum CellState {
    EMPTY,          // Empty water
    SHIP,           // Has a ship (undamaged)
    HIT,            // Ship hit but not sunk
    MISS,           // Shot missed
    SUNK            // Ship completely sunk
}