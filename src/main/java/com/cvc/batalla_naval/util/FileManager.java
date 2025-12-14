package com.cvc.batalla_naval.util;

import com.cvc.batalla_naval.model.GameModel;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String SAVE_FILE = "battleship.sav";
    private static final String PLAYER_FILE = "player.txt";
    private static final String STATS_FILE = "stats.csv";

    public void saveGame(GameModel gameModel) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(gameModel);
        }
    }

    public GameModel loadGame() throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(SAVE_FILE))) {
            return (GameModel) ois.readObject();
        }
    }

    public void savePlayerData(String name, int score, int games) throws IOException {
        String data = name + "," + score + "," + games + "," + System.currentTimeMillis();
        Files.write(Paths.get(PLAYER_FILE), data.getBytes());
    }

    public String[] loadPlayerData() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(PLAYER_FILE));
        if (!lines.isEmpty()) {
            return lines.get(0).split(",");
        }
        return new String[]{"Jugador", "0", "0", "0"};
    }

    public void saveStats(String name, int score, boolean won) throws IOException {
        String data = name + "," + score + "," + (won ? "WIN" : "LOSE") +
                "," + System.currentTimeMillis() + "\n";

        try (FileWriter fw = new FileWriter(STATS_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(data);
        }
    }

    public List<String[]> loadStats() throws IOException {
        List<String[]> stats = new ArrayList<>();
        if (Files.exists(Paths.get(STATS_FILE))) {
            List<String> lines = Files.readAllLines(Paths.get(STATS_FILE));
            for (String line : lines) {
                stats.add(line.split(","));
            }
        }
        return stats;
    }

    public boolean savedGameExists() {
        return new File(SAVE_FILE).exists();
    }
}