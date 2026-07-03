package com.apex.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class SaveManager {

    private static final String HIGH_SCORE_FILE = "highscore.txt";
    private static final String GARAGE_FILE = "garage.properties";

    public static void saveHighScore(int score) {
        int currentHigh = loadHighScore();
        if (score <= currentHigh) {
            return;
        }

        try {
            File file = new File(HIGH_SCORE_FILE);
            FileWriter writer = new FileWriter(file);
            writer.write(String.valueOf(score));
            writer.close();
            System.out.println("New High Score Saved: " + score);
        } catch (IOException e) {
            System.out.println("Error saving high score: " + e.getMessage());
        }
    }

    public static int loadHighScore() {
        try {
            File file = new File(HIGH_SCORE_FILE);
            if (!file.exists()) {
                return 0;
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line = reader.readLine();
            reader.close();

            if (line != null && !line.isEmpty()) {
                return Integer.parseInt(line);
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading high score: " + e.getMessage());
        }
        return 0;
    }

    public static void saveEquippedEngine(String engineName) {
        Properties props = new Properties();
        props.setProperty("equippedEngine", engineName);

        try (FileOutputStream out = new FileOutputStream(GARAGE_FILE)) {
            props.store(out, "Apex Autoworks Garage Data");
            System.out.println("Garage Saved. Equipped: " + engineName);
        } catch (IOException e) {
            System.out.println("Failed to save garage: " + e.getMessage());
        }
    }

    public static String loadEquippedEngine() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(GARAGE_FILE)) {
            props.load(in);
            return props.getProperty("equippedEngine", "V8Engine");
        } catch (IOException e) {
            System.out.println("No garage file found. Defaulting to V8.");
            return "V8Engine";
        }
    }
}