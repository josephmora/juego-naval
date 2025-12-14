package com.cvc.batalla_naval.util;

public class GameTimer extends Thread {
    private int seconds;
    private boolean running;

    public GameTimer() {
        this.seconds = 0;
        this.running = true;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(1000);
                seconds++;
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void stopTimer() {
        running = false;
        this.interrupt();
    }

    public int getElapsedSeconds() {
        return seconds;
    }

    public String getFormattedTime() {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;

        return String.format("%02d:%02d:%02d", hours, minutes, secs);
    }
}