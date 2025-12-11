package com.cvc.batalla_naval.persistence;

import com.cvc.batalla_naval.Model.GameState;
import com.cvc.batalla_naval.exceptions.GameException;

/**
 * Manages game persistence using both serializable and plain text files.
 * Follows Single Responsibility Principle.
 */
public class GamePersistenceManager {
    private final ISerializableFileHandler serializableHandler;
    private final IPlainTextFileHandler plainTextHandler;
    private static final String SAVE_FILE = "game_state.ser";
    private static final String STATS_FILE = "player_stats.csv";
    private static final String GAME_LOG = "game_log.txt";

    public GamePersistenceManager() {
        this.serializableHandler = new SerializableFileHandler();
        this.plainTextHandler = new PlainTextFileHandler();
    }

    /**
     * Saves the complete game state.
     */
    public void saveGame(GameState gameState) throws GameException {
        serializableHandler.serialize(SAVE_FILE, gameState);
        logGameEvent("Game saved at: " + gameState.getSaveDate());
    }

    /**
     * Loads the saved game state.
     */
    public GameState loadGame() throws GameException {
        GameState state = (GameState) serializableHandler.deserialize(SAVE_FILE);
        logGameEvent("Game loaded at: " + new java.util.Date());
        return state;
    }

    /**
     * Auto-saves the game state.
     */
    public void autoSave(GameState gameState) {
        try {
            saveGame(gameState);
            System.out.println("Game auto-saved successfully");
        } catch (GameException e) {
            System.err.println("Auto-save failed: " + e.getMessage());
        }
    }

    /**
     * Saves player statistics.
     */
    public void savePlayerStats(String nickname, int score, int gamesPlayed,
                                int gamesWon, double accuracy) throws GameException {
        plainTextHandler.savePlayerStats(nickname, score, gamesPlayed, gamesWon, accuracy);
    }

    /**
     * Logs game events to a text file.
     */
    public void logGameEvent(String event) {
        try {
            String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new java.util.Date());
            plainTextHandler.appendToFile(GAME_LOG, "[" + timestamp + "] " + event);
        } catch (GameException e) {
            System.err.println("Failed to log event: " + e.getMessage());
        }
    }

    /**
     * Checks if a saved game exists.
     */
    public boolean savedGameExists() {
        return new File(SAVE_FILE).exists();
    }

    /**
     * Gets the save file path.
     */
    public String getSaveFilePath() {
        return new File(SAVE_FILE).getAbsolutePath();
    }
}