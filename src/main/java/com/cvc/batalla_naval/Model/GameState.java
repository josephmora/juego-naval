package com.cvc.batalla_naval.Model;

import java.io.Serializable;
import java.util.Date;

/**
 * Represents the complete state of the game for serialization.
 */
public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Player humanPlayer;
    private final ComputerPlayer computerPlayer;
    private final GamePhase currentPhase;
    private final boolean isHumanTurn;
    private final Date saveDate;
    private final int turnCount;

    public GameState(Player humanPlayer, ComputerPlayer computerPlayer,
                     GamePhase currentPhase, boolean isHumanTurn, int turnCount) {
        this.humanPlayer = humanPlayer;
        this.computerPlayer = computerPlayer;
        this.currentPhase = currentPhase;
        this.isHumanTurn = isHumanTurn;
        this.turnCount = turnCount;
        this.saveDate = new Date();
    }

    // Getters
    public Player getHumanPlayer() { return humanPlayer; }
    public ComputerPlayer getComputerPlayer() { return computerPlayer; }
    public GamePhase getCurrentPhase() { return currentPhase; }
    public boolean isHumanTurn() { return isHumanTurn; }
    public Date getSaveDate() { return saveDate; }
    public int getTurnCount() { return turnCount; }

    /**
     * Enum for game phases.
     */
    public enum GamePhase {
        SHIP_PLACEMENT,
        BATTLE,
        GAME_OVER
    }
}