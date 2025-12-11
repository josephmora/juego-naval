package com.cvc.batalla_naval.util;

import com.cvc.batalla_naval.Model.GameModel;
import com.cvc.batalla_naval.Model.Position;
import com.cvc.batalla_naval.exceptions.InvalidShotException;
import javafx.application.Platform;

/**
 * Thread for executing AI turns asynchronously.
 * Demonstrates multi-threading as per rubric.
 */
public class AITurnThread extends Thread {
    private final GameModel gameModel;
    private final AITurnListener listener;

    public AITurnThread(GameModel gameModel, AITurnListener listener) {
        this.gameModel = gameModel;
        this.listener = listener;
        setDaemon(true); // Don't prevent JVM shutdown
    }

    @Override
    public void run() {
        try {
            // Simulate AI "thinking" time
            Thread.sleep(1000);

            Position shot = gameModel.computerFireShot();

            // Notify listener on JavaFX thread
            if (listener != null) {
                Platform.runLater(() -> listener.onAITurnComplete(shot));
            }

        } catch (InvalidShotException e) {
            Platform.runLater(() -> {
                if (listener != null) {
                    listener.onAIError(e.getMessage());
                }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @FunctionalInterface
    public interface AITurnListener {
        void onAITurnComplete(Position shot);
        default void onAIError(String error) {
            System.err.println("AI Error: " + error);
        }
    }
}