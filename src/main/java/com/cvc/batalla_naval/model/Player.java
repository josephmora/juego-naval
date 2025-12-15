package com.cvc.batalla_naval.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class Player implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;
    private final Board board;
    private int score;

    public Player(String name) {
        this.name = name;
        this.board = new Board();
        this.score = 0;
    }

    public String getName() { return name; }
    public Board getBoard() { return board; }
    public int getScore() { return score; }

    public void addScore(int points) {
        score += points;
    }

    public boolean placeShip(Ship ship) {
        return board.placeShip(ship);
    }

    /**
     * Returns the number of ships placed on the board.
     */
    public int getShipCount() {
        return board.getShips().size();
    }

    public Board.ShotResult shoot(Player opponent, Position pos) {
        Board.ShotResult result = opponent.getBoard().shoot(pos);

        if (result == Board.ShotResult.HIT) {
            addScore(100);
        } else if (result == Board.ShotResult.SUNK) {
            addScore(500);
        }

        return result;
    }
}