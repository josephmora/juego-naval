package com.cvc.batalla_naval.model;

import java.io.Serializable;

public class Player implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final Board board;
    private int score;
    private int shotsFired;
    private int hits;

    public Player(String name) {
        this.name = name;
        this.board = new Board();
        this.score = 0;
        this.shotsFired = 0;
        this.hits = 0;
    }

    public String getName() { return name; }
    public Board getBoard() { return board; }
    public int getScore() { return score; }
    public int getShotsFired() { return shotsFired; }
    public int getHits() { return hits; }
    public double getAccuracy() {
        return shotsFired == 0 ? 0 : (double) hits / shotsFired * 100;
    }

    public boolean placeShip(Ship ship) {
        return board.placeShip(ship);
    }

    public Board.ShotResult shoot(Player opponent, Position pos) {
        Board.ShotResult result = opponent.getBoard().shoot(pos);

        shotsFired++;
        if (result == Board.ShotResult.HIT || result == Board.ShotResult.SUNK) {
            hits++;
            score += 100;
        }
        if (result == Board.ShotResult.SUNK) {
            score += 400; // Bonus por hundir
        }

        return result;
    }

    public boolean hasLost() {
        return board.allShipsSunk();
    }
}