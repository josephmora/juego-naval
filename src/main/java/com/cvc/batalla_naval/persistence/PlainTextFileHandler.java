package com.cvc.batalla_naval.persistence;

import com.cvc.batalla_naval.exceptions.GameException;
import java.io.*;

/**
 * Implementation for handling plain text files (CSV format).
 */
public class PlainTextFileHandler implements IPlainTextFileHandler {

    @Override
    public void writeToFile(String fileName, String content) throws GameException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(content);
            writer.flush();
        } catch (IOException e) {
            throw new GameException("Error writing to file: " + fileName, e);
        }
    }

    @Override
    public String[] readFromFile(String fileName) throws GameException {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            return reader.lines().toArray(String[]::new);
        } catch (IOException e) {
            throw new GameException("Error reading from file: " + fileName, e);
        }
    }

    @Override
    public void appendToFile(String fileName, String content) throws GameException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write(content);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new GameException("Error appending to file: " + fileName, e);
        }
    }

    /**
     * Saves player statistics to CSV file.
     */
    public void savePlayerStats(String nickname, int score, int gamesPlayed,
                                int gamesWon, double accuracy) throws GameException {
        String header = "nickname,score,games_played,games_won,accuracy,date";
        String data = String.format("%s,%d,%d,%d,%.2f,%s",
                nickname, score, gamesPlayed, gamesWon, accuracy,
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));

        File file = new File("player_stats.csv");
        if (!file.exists() || file.length() == 0) {
            writeToFile("player_stats.csv", header);
        }

        appendToFile("player_stats.csv", data);
    }

    /**
     * Reads player statistics from CSV file.
     */
    public java.util.List<String[]> readPlayerStats() throws GameException {
        String[] lines = readFromFile("player_stats.csv");
        java.util.List<String[]> stats = new java.util.ArrayList<>();

        // Skip header
        for (int i = 1; i < lines.length; i++) {
            stats.add(lines[i].split(","));
        }

        return stats;
    }
}