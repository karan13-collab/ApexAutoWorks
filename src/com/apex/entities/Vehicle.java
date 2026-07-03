package com.apex.entities;

import com.apex.entities.components.Engine;
import com.apex.entities.components.V8Engine;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import com.apex.physics.Collidable;

public class Vehicle extends MobileEntity implements Collidable {

    private Engine currentEngine;
    private double currentFuel;
    private final double MAX_FUEL = 100.0;
    private boolean outOfFuelTriggered = false;
    private Image carSprite;
    private double currentGrip = 1.0;
    private double currentSpeedModifier = 1.0;
    private double spinOutTimer = 0;
    private boolean isSpinningOut = false;

    private double immunityTimer = 0;
    private static final double IMMUNITY_DURATION = 300.0;

    public Vehicle(double startX, double startY, Engine startingEngine) {
        super(startX, startY, 40, 80);
        this.currentEngine = startingEngine;
        this.currentFuel = MAX_FUEL;

        String imageName = startingEngine.getClass().getSimpleName() + ".png";
        try {
            carSprite = ImageIO.read(new File(imageName));
            double aspectRatio = carSprite.getWidth(null) / (double) carSprite.getHeight(null);
            this.setWidth((int) (80 * aspectRatio));
        } catch (IOException e) {
            System.out.println("Could not find " + imageName + "! Using fallback rectangle.");
        }
    }

    public Vehicle(double startX, double startY) {
        this(startX, startY, new V8Engine());
    }

    public void activateImmunity() {
        immunityTimer = IMMUNITY_DURATION;
        System.out.println("IMMUNITY ACTIVATED! (" + IMMUNITY_DURATION + "s)");
    }

    public boolean isImmune() {
        return immunityTimer > 0;
    }

    public double getImmunityTimer() {
        return immunityTimer;
    }

    public void swapEngine(Engine newEngine) {
        this.currentEngine = newEngine;
        System.out.println("Engine swapped to: " + newEngine.getName());
    }

    public void accelerate(double throttlePercentage) {
        if (currentFuel > 0) {
            double acceleration = (currentEngine.getHorsepower() * throttlePercentage) / 50000.0;
            this.setVelocityY(this.getVelocityY() - acceleration);

            double dynamicMaxSpeed = (8.0 + (currentEngine.getHorsepower() / 120.0)) * currentSpeedModifier;
            if (this.getVelocityY() < -dynamicMaxSpeed) {
                this.setVelocityY(-dynamicMaxSpeed);
            }

            this.currentFuel -= currentEngine.getFuelEfficiency();

            if (this.currentFuel <= 0 && !outOfFuelTriggered) {
                this.currentFuel = 0;
                outOfFuelTriggered = true;
                com.apex.events.EventManager.getInstance().dispatch(new com.apex.events.FuelEmptyEvent(this));
            }
        }
    }

    public void triggerSpinOut() {
        if (!isSpinningOut) {
            System.out.println("SPIN OUT! You hit oil!");
            isSpinningOut = true;
            spinOutTimer = 120.0;
            this.setVelocityX(Math.random() > 0.5 ? 20.0 : -20.0);
        }
    }

    public void steer(double direction) {
        if (isSpinningOut) return;
        double steeringPush = direction * (2.0 * currentGrip);
        this.setVelocityX(this.getVelocityX() + steeringPush);
        if (this.getVelocityX() > 15.0)  this.setVelocityX(15.0);
        if (this.getVelocityX() < -15.0) this.setVelocityX(-15.0);
    }

    public double getForwardSpeed() { return -this.getVelocityY(); }

    public void refuel(double amount) {
        this.currentFuel = Math.min(this.currentFuel + amount, MAX_FUEL);
        System.out.println("Refueled! Current fuel: " + this.currentFuel);
    }

    public void setEnvironmentModifiers(double grip, double speedModifier) {
        this.currentGrip = grip;
        this.currentSpeedModifier = speedModifier;
    }

    @Override
    public void update(double deltaTime) {
        if (immunityTimer > 0) {
            immunityTimer -= deltaTime;
            if (immunityTimer < 0) immunityTimer = 0;
        }

        if (isSpinningOut) {
            spinOutTimer -= deltaTime;
            if (spinOutTimer <= 0) {
                isSpinningOut = false;
                System.out.println("Regained control!");
            }
        }

        double actualGrip = isSpinningOut ? 0.0 : currentGrip;
        double frictionMultiplier = 1.0 - (actualGrip * 0.2);
        this.setVelocityX(this.getVelocityX() * frictionMultiplier);
        this.setX(this.getX() + (this.getVelocityX() * deltaTime));
    }

    @Override
    public void render(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int drawX      = (int) getX();
        int drawY      = (int) getY();
        int drawWidth  = (int) getWidth();
        int drawHeight = (int) getHeight();

        if (immunityTimer > 0) {
            float pulse = 0.45f + 0.25f * (float) Math.sin(immunityTimer * 10.0);
            int margin = 10;

            g.setColor(new Color(0, 200, 255, (int) (pulse * 60)));
            g.fillOval(drawX - margin, drawY - margin,
                    drawWidth + margin * 2, drawHeight + margin * 2);

            g.setColor(new Color(0, 220, 255, (int) (pulse * 255)));
            g.setStroke(new BasicStroke(3));
            g.drawOval(drawX - margin, drawY - margin,
                    drawWidth + margin * 2, drawHeight + margin * 2);
            g.setStroke(new BasicStroke(1));
        }

        if (carSprite != null) {
            g.drawImage(carSprite, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.setColor(Color.BLUE);
            g.fillRect(drawX, drawY, drawWidth, drawHeight);
        }

        g.setColor(Color.RED);
        int fuelBarWidth = (int) (drawWidth * (currentFuel / MAX_FUEL));
        g.fillRect(drawX, drawY - 10, fuelBarWidth, 5);
    }

    @Override
    public Rectangle getHitbox() {
        return new Rectangle((int) getX(), (int) getY(), (int) getWidth(), (int) getHeight());
    }
}