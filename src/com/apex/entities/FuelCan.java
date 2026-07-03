package com.apex.entities;

import com.apex.physics.Collidable;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class FuelCan extends MobileEntity implements Collidable {
    private static Image fuelSprite;

    static {
        try {
            fuelSprite = ImageIO.read(new File("fuel.png"));
        } catch (IOException e) {
            System.out.println("Could not find fuel.png!");
        }
    }

    public FuelCan(double startX, double startY) {
        super(startX, startY, 30, 30);
    }

    @Override
    public void update(double deltaTime) {
        this.setY(this.getY() + (this.getVelocityY() * deltaTime));

        if (this.getY() > 600) {
            this.destroy();
        }
    }

    @Override
    public void render(Graphics2D g) {
        int drawX = (int) this.getX();
        int drawY = (int) this.getY();
        int drawWidth = (int) this.getWidth();
        int drawHeight = (int) this.getHeight();

        if (fuelSprite != null) {
            g.drawImage(fuelSprite, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.setColor(Color.RED);
            g.fillRect(drawX, drawY, drawWidth, drawHeight);
        }
    }

    @Override
    public Rectangle getHitbox() {
        return new Rectangle((int) this.getX(), (int) this.getY(), (int) this.getWidth(), (int) this.getHeight());
    }
}