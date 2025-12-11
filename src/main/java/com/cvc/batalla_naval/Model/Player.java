package com.cvc.batalla_naval.Model;

import java.io.Serializable;

/**
 * Represents a player in the game.
 * Implements Serializable for game state persistence.
 */
public class Player implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nickname;
    private final Board board;
    private int score;
    private int shotsFired;
    private int hits;

    public Player(String nickname) {
        this.nickname = nickname;
        this.board = new Board();
        this.score = 0;
        this.shotsFired = 0;
        this.hits = 0;
    }

    /**
     * Places a ship on the player's board.
     */
    public void placeShip(Ship ship) throws InvalidPlacementException {
        board.placeShip(ship);
    }

    /**
     * Records a shot result.
     */
    public void recordShot(boolean hit) {
        shotsFired++;
        if (hit) {
            hits++;
            score += 100;
        }
    }

    /**
     * Adds bonus points for sinking a ship.
     */
    public void addSinkBonus(int bonus) {
        score += bonus;
    }

    // Getters
    public String getNickname() { return nickname; }
    public Board getBoard() { return board; }
    public int getScore() { return score; }
    public int getShotsFired() { return shotsFired; }
    public int getHits() { return hits; }
    public double getAccuracy() {
        return shotsFired == 0 ? 0 : (double) hits / shotsFired * 100;
    }
}