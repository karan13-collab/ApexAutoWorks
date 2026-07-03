package com.apex.entities;

import com.apex.core.Renderable;
import com.apex.core.Updatable;

public abstract class GameObject implements Updatable, Renderable {

    private double x;
    private double y;
    private int width;
    private int height;
    private boolean isDestroyed;

    public GameObject(double startX, double startY, int width, int height) {
        this.x = startX;
        this.y = startY;
        this.width = width;
        this.height = height;
        this.isDestroyed = false;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }

    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }

    public boolean isDestroyed() { return isDestroyed; }
    public void destroy() { this.isDestroyed = true; }
}