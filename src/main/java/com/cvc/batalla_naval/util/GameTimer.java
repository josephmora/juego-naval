package com.cvc.batalla_naval.util;

import javafx.application.Platform;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Game timer thread for tracking game duration.
 * Demonstrates multi-threading as per rubric.
 */
public class GameTimer extends Thread {
    private final AtomicInteger seconds;
    private volatile boolean running;
    private TimerUpdateListener listener;

    public GameTimer() {
        this.seconds = new AtomicInteger(0);
        this.running = false;
    }

    public void setUpdateListener(TimerUpdateListener listener) {
        this.listener = listener;
    }

    @Override
    public void run() {
        running = true;

        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(1000); // Sleep for 1 second
                int currentSeconds = seconds.incrementAndGet();

                // Update UI on JavaFX thread
                if (listener != null) {
                    Platform.runLater(() ->
                            listener.onTimerUpdate(currentSeconds)
                    );
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stopTimer() {
        running = false;
        this.interrupt();
    }

    public int getElapsedSeconds() {
        return seconds.get();
    }

    public String getFormattedTime() {
        int totalSeconds = seconds.get();
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int secs = totalSeconds % 60;

        return String.format("%02d:%02d:%02d", hours, minutes, secs);
    }

    @FunctionalInterface
    public interface TimerUpdateListener {
        void onTimerUpdate(int seconds);
    }
}