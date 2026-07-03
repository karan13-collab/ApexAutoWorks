package com.apex.ui;

import com.apex.core.Renderable;
import com.apex.core.Updatable;
import com.apex.entities.FuelCan;
import com.apex.entities.ImmunityPowerup;
import com.apex.entities.MobileEntity;
import com.apex.entities.Obstacle;
import com.apex.entities.OilSlick;
import com.apex.entities.Vehicle;
import com.apex.events.*;
import com.apex.entities.components.Engine;
import com.apex.entities.components.EngineFactory;
import com.apex.io.SaveManager;
import com.apex.physics.Collidable;
import javax.swing.SwingUtilities;
import java.awt.Font;
import java.awt.Window;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import com.apex.environment.Weather;

public class GamePanel extends JPanel implements EventListener {

    private Vehicle playerCar;
    private List<FuelCan> activeFuelCans;
    private List<Obstacle> activeObstacles;
    private List<OilSlick> activeOilSlicks = new ArrayList<>();
    private List<ImmunityPowerup> activeImmunityPowerups = new ArrayList<>();
    private Weather currentWeather;

    private boolean isAccelerating = false;
    private boolean isSteeringLeft = false;
    private boolean isSteeringRight = false;
    private boolean isGameOver = false;

    private double fuelSpawnTimer = 0;
    private final double FUEL_SPAWN_INTERVAL = 300.0;

    private double immunitySpawnTimer = 0;
    private final double IMMUNITY_SPAWN_INTERVAL = 600.0;

    private double roadOffset = 0;
    private double distanceTraveled = 0;
    private int highScore = 0;

    private double spawnTimer = 0;
    private double currentSpawnInterval = 90.0;
    private final double MIN_SPAWN_INTERVAL = 30.0;
    private Random random;

    private double oilSpawnTimer = 0;
    private final double OIL_SPAWN_INTERVAL = 400.0;

    public GamePanel() {
        this.setPreferredSize(new Dimension(800, 600));
        this.setBackground(Color.DARK_GRAY);
        this.setFocusable(true);

        String savedEngineType = SaveManager.loadEquippedEngine();
        Engine equippedEngine = EngineFactory.createEngine(savedEngineType);
        currentWeather = Weather.getRandomWeather();
        System.out.println("Weather today is: " + currentWeather.name());

        playerCar = new Vehicle(380, 450, equippedEngine);
        System.out.println("Game Loaded with: " + equippedEngine.getName());

        Updatable    asUpdatable    = playerCar;
        Renderable   asRenderable   = playerCar;
        Collidable   asCollidable   = playerCar;
        MobileEntity asMobileEntity = playerCar;

        activeObstacles = new ArrayList<>();
        activeFuelCans = new ArrayList<>();
        random = new Random();

        EventManager.getInstance().subscribe(this);

        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (isGameOver) {
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        Window currentWindow = SwingUtilities.getWindowAncestor(GamePanel.this);
                        if (currentWindow != null) currentWindow.dispose();
                        new MainMenu().setVisible(true);
                    }
                    return;
                }
                if (e.getKeyCode() == KeyEvent.VK_W || e.getKeyCode() == KeyEvent.VK_UP)    isAccelerating  = true;
                if (e.getKeyCode() == KeyEvent.VK_A || e.getKeyCode() == KeyEvent.VK_LEFT)  isSteeringLeft  = true;
                if (e.getKeyCode() == KeyEvent.VK_D || e.getKeyCode() == KeyEvent.VK_RIGHT) isSteeringRight = true;
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_W || e.getKeyCode() == KeyEvent.VK_UP)    isAccelerating  = false;
                if (e.getKeyCode() == KeyEvent.VK_A || e.getKeyCode() == KeyEvent.VK_LEFT)  isSteeringLeft  = false;
                if (e.getKeyCode() == KeyEvent.VK_D || e.getKeyCode() == KeyEvent.VK_RIGHT) isSteeringRight = false;
            }
        });

        highScore = SaveManager.loadHighScore();
    }

    @Override
    public void onEvent(Event event) {
        if (event instanceof FuelEmptyEvent) {
            isGameOver = true;
            isAccelerating = false;
        } else if (event instanceof CollisionEvent) {
            if (!playerCar.isImmune()) {
                System.out.println("CRASH! You hit an obstacle!");
                isGameOver = true;
                isAccelerating = false;
                playerCar.setVelocityY(0);
            } else {
                System.out.println("Rock blocked by immunity shield!");
            }
        } else if (event instanceof SpinOutEvent) {
            if (!playerCar.isImmune()) {
                SpinOutEvent spinEvent = (SpinOutEvent) event;
                spinEvent.getAffectedVehicle().triggerSpinOut();
            } else {
                System.out.println("Oil blocked by immunity shield!");
            }
        }
        SaveManager.saveHighScore((int) distanceTraveled);
    }

    public void updateGame(double deltaTime) {
        if (isGameOver) {
            playerCar.update(deltaTime);
            roadOffset += playerCar.getForwardSpeed() * deltaTime;
            roadOffset %= 60;
            for (Obstacle obs : activeObstacles) obs.update(deltaTime);
            return;
        }

        playerCar.setEnvironmentModifiers(currentWeather.grip, currentWeather.speedModifier);
        if (isAccelerating) playerCar.accelerate(100.0);

        if      (isSteeringLeft  && !isSteeringRight) playerCar.steer(-1.0);
        else if (isSteeringRight && !isSteeringLeft)  playerCar.steer(1.0);
        else                                           playerCar.steer(0.0);

        playerCar.update(deltaTime);

        if (playerCar.getX() < 150) playerCar.setX(150);
        if (playerCar.getX() > 610) playerCar.setX(610);

        roadOffset += playerCar.getForwardSpeed() * deltaTime;
        roadOffset %= 60;
        distanceTraveled += (playerCar.getForwardSpeed() * deltaTime) / 10.0;

        currentSpawnInterval = Math.max(MIN_SPAWN_INTERVAL, 90.0 - (distanceTraveled * 0.05));

        if (playerCar.getForwardSpeed() > 5) {
            spawnTimer += deltaTime;
            oilSpawnTimer += deltaTime;
            fuelSpawnTimer += deltaTime;
            immunitySpawnTimer += deltaTime;

            if (spawnTimer >= currentSpawnInterval) {
                spawnTimer = 0;
                int randomX = 150 + random.nextInt(410);
                activeObstacles.add(new Obstacle(randomX, -150));
            }

            if (oilSpawnTimer >= OIL_SPAWN_INTERVAL) {
                oilSpawnTimer = 0;
                int randomX = 150 + random.nextInt(410);
                activeOilSlicks.add(new OilSlick(randomX, -150));
            }

            if (fuelSpawnTimer >= FUEL_SPAWN_INTERVAL) {
                fuelSpawnTimer = 0;
                int randomX = 150 + random.nextInt(410);
                activeFuelCans.add(new FuelCan(randomX, -150));
            }

            if (immunitySpawnTimer >= IMMUNITY_SPAWN_INTERVAL) {
                immunitySpawnTimer = 0;
                if (random.nextDouble() < 0.5) {
                    int randomX = 150 + random.nextInt(410);
                    activeImmunityPowerups.add(new ImmunityPowerup(randomX, -150));
                    System.out.println("Immunity powerup spawned!");
                }
            }
        }

        Iterator<FuelCan> fuelIterator = activeFuelCans.iterator();
        while (fuelIterator.hasNext()) {
            FuelCan fuel = fuelIterator.next();
            fuel.setVelocityY(playerCar.getForwardSpeed());
            fuel.update(deltaTime);
            if (playerCar.getHitbox().intersects(fuel.getHitbox())) {
                playerCar.refuel(25.0);
                fuel.destroy();
            }
            if (fuel.isDestroyed()) fuelIterator.remove();
        }

        Iterator<Obstacle> obstacleIterator = activeObstacles.iterator();
        while (obstacleIterator.hasNext()) {
            Obstacle obs = obstacleIterator.next();
            obs.setVelocityY(playerCar.getForwardSpeed());
            obs.update(deltaTime);
            if (playerCar.getHitbox().intersects(obs.getHitbox())) {
                EventManager.getInstance().dispatch(new CollisionEvent(playerCar, obs));
            }
            if (obs.isDestroyed()) obstacleIterator.remove();
        }

        Iterator<OilSlick> oilIterator = activeOilSlicks.iterator();
        while (oilIterator.hasNext()) {
            OilSlick oil = oilIterator.next();
            oil.setVelocityY(playerCar.getForwardSpeed());
            oil.update(deltaTime);
            if (playerCar.getHitbox().intersects(oil.getHitbox())) {
                EventManager.getInstance().dispatch(new SpinOutEvent(playerCar));
                oil.destroy();
            }
            if (oil.isDestroyed()) oilIterator.remove();
        }

        Iterator<ImmunityPowerup> immunityIterator = activeImmunityPowerups.iterator();
        while (immunityIterator.hasNext()) {
            ImmunityPowerup powerup = immunityIterator.next();
            powerup.setVelocityY(playerCar.getForwardSpeed());
            powerup.update(deltaTime);
            if (playerCar.getHitbox().intersects(powerup.getHitbox())) {
                playerCar.activateImmunity();
                powerup.destroy();
            }
            if (powerup.isDestroyed()) immunityIterator.remove();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(currentWeather.grassColor);
        g2d.fillRect(0,   0, 150, 600);
        g2d.fillRect(650, 0, 150, 600);

        g2d.setColor(Color.WHITE);
        for (int i = -60; i < 660; i += 60) {
            g2d.fillRect(395, i + (int) roadOffset, 10, 30);
        }

        for (Obstacle obs : activeObstacles)             obs.render(g2d);
        for (FuelCan fuel : activeFuelCans)              fuel.render(g2d);
        for (OilSlick oil : activeOilSlicks)             oil.render(g2d);
        for (ImmunityPowerup ip : activeImmunityPowerups) ip.render(g2d);
        playerCar.render(g2d);

        g2d.setColor(Color.WHITE);
        g2d.drawString("Distance: "   + (int) distanceTraveled + "m", 20, 30);
        g2d.drawString("High Score: " + highScore + "m",               20, 50);
        g2d.drawString("Weather: "    + currentWeather.name(),        670, 30);

        if (playerCar.isImmune()) {
            double secsRemaining = playerCar.getImmunityTimer() / 60.0;
            g2d.setColor(new Color(0, 220, 255));
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            g2d.drawString(String.format("IMMUNE  %.1fs", secsRemaining), 20, 80);
            g2d.setFont(getFont()); // restore default font
        }

        if (isGameOver) {
            g2d.setColor(Color.RED);
            g2d.drawString("GAME OVER!", 360, 300);
            g2d.setColor(Color.WHITE);
            g2d.drawString("Press ESC to return to Garage", 320, 370);
            if ((int) distanceTraveled > highScore) {
                g2d.setColor(Color.YELLOW);
                g2d.drawString("NEW HIGH SCORE!", 340, 330);
            }
        }
    }
}