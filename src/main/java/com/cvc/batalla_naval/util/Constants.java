package com.cvc.batalla_naval.util;

/**
 * Application-wide constants.
 */
public class Constants {
    // Board constants
    public static final int BOARD_SIZE = 10;
    public static final int CELL_SIZE = 40;

    // Ship counts
    public static final int AIRCRAFT_CARRIER_COUNT = 1;
    public static final int SUBMARINE_COUNT = 2;
    public static final int DESTROYER_COUNT = 3;
    public static final int FRIGATE_COUNT = 4;

    // Scoring
    public static final int HIT_SCORE = 100;
    public static final int SUNK_BONUS = 500;
    public static final int VICTORY_BONUS = 1000;

    // File paths
    public static final String SAVE_FILE = "game_state.ser";
    public static final String STATS_FILE = "player_stats.csv";
    public static final String LOG_FILE = "game_log.txt";

    // Colors (JavaFX CSS)
    public static final String COLOR_WATER = "#60a5fa";
    public static final String COLOR_SHIP = "#93c5fd";
    public static final String COLOR_HIT = "#fed7aa";
    public static final String COLOR_MISS = "#bfdbfe";
    public static final String COLOR_SUNK = "#fca5a5";

    // Game messages
    public static final String MSG_HIT = "¡TOCADO!";
    public static final String MSG_MISS = "AGUA";
    public static final String MSG_SUNK = "¡HUNDIDO!";
    public static final String MSG_VICTORY = "¡VICTORIA!";
    public static final String MSG_DEFEAT = "DERROTA";
}