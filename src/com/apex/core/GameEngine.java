package com.apex.core;

import com.apex.ui.GamePanel;

public class GameEngine implements Runnable {

    private boolean isRunning;
    private Thread gameThread;
    private GamePanel gamePanel;

    private final int TARGET_FPS = 60;
    private final long OPTIMAL_TIME = 1000000000 / TARGET_FPS;

    public GameEngine(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }

    public synchronized void start() {
        if (isRunning) return;
        isRunning = true;
        gameThread = new Thread(this, "ApexEngineThread");
        gameThread.start();
    }

    public synchronized void stop() {
        isRunning = false;
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        long lastLoopTime = System.nanoTime();

        while (isRunning) {
            long now = System.nanoTime();
            long updateLength = now - lastLoopTime;
            lastLoopTime = now;

            double delta = updateLength / ((double) OPTIMAL_TIME);

            update(delta);

            render();

            try {
                long sleepTime = (lastLoopTime - System.nanoTime() + OPTIMAL_TIME) / 1000000;
                if (sleepTime > 0) {
                    Thread.sleep(sleepTime);
                }
            } catch (InterruptedException e) {
                System.out.println("Thread sleep interrupted.");
            }
        }
    }

    private void update(double deltaTime) {
        if (gamePanel != null) {
            gamePanel.updateGame(deltaTime);
        }
    }

    private void render() {
        if (gamePanel != null) {
            gamePanel.repaint();
        }
    }
}