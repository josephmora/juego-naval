package com.cvc.batalla_naval.model;

public enum CellState {
    EMPTY,      // Vacío
    SHIP,       // Barco (no dañado)
    HIT,        // Golpeado
    MISS,       // Agua
    SUNK        // Hundido
}