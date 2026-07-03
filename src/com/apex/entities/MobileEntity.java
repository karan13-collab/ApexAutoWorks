package com.apex.entities;

public abstract class MobileEntity extends GameObject {

    private double velocityX;
    private double velocityY;

    public MobileEntity(double startX, double startY, int width, int height) {
        super(startX, startY, width, height);
    }

    public double getVelocityX() { return velocityX; }
    public void setVelocityX(double velocityX) { this.velocityX = velocityX; }

    public double getVelocityY() { return velocityY; }
    public void setVelocityY(double velocityY) { this.velocityY = velocityY; }

    @Override
    public abstract void update(double deltaTime);
}