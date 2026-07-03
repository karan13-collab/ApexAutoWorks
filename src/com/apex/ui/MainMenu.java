package com.apex.ui;

import com.apex.core.GameEngine;
import com.apex.io.SaveManager;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle("Apex Autoworks - Garage");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new GridLayout(5, 1, 10, 10)); // 5 rows, 1 column

        // 2. Add Title
        JLabel title = new JLabel("APEX AUTOWORKS", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title);

        // 3. Add High Score Label
        int highScore = SaveManager.loadHighScore();
        JLabel scoreLabel = new JLabel("High Score: " + highScore + "m", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        add(scoreLabel);

        // 4. Add Equipped Engine Status
        String currentEngine = SaveManager.loadEquippedEngine();
        JLabel engineLabel = new JLabel("Equipped Engine: " + currentEngine, SwingConstants.CENTER);
        engineLabel.setForeground(Color.BLUE);
        add(engineLabel);

        JPanel buttonPanel = new JPanel();
        JButton btnEco = new JButton("Eco I4 (Slow/High Fuel) ");
        JButton btnV8 = new JButton("V8 (Balanced)");
        JButton btnSports = new JButton("Sports V12 (Fast/Low Fuel)");

        btnEco.addActionListener(e -> equipEngine("EcoEngine", engineLabel));
        btnV8.addActionListener(e -> equipEngine("V8Engine", engineLabel));
        btnSports.addActionListener(e -> equipEngine("SportsEngine", engineLabel));

        buttonPanel.add(btnEco);
        buttonPanel.add(btnV8);
        buttonPanel.add(btnSports);
        add(buttonPanel);

        JButton startBtn = new JButton("START GAME");
        startBtn.setFont(new Font("Arial", Font.BOLD, 18));
        startBtn.setBackground(new Color(34, 139, 34)); // Forest Green
        startBtn.setForeground(Color.WHITE);

        startBtn.addActionListener(e -> startGame());
        add(startBtn);
    }

    private void equipEngine(String engineName, JLabel label) {
        SaveManager.saveEquippedEngine(engineName);
        label.setText("Equipped Engine: " + engineName);
    }

    private void startGame() {
        this.dispose();

        JFrame window = new JFrame("Apex Autoworks");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);

        GamePanel gamePanel = new GamePanel();
        window.add(gamePanel);

        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);

        GameEngine engine = new GameEngine(gamePanel);
        engine.start();
    }
}