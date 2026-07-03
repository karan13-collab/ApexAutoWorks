package com.apex.entities;

import com.apex.physics.Collidable;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Obstacle extends MobileEntity implements Collidable {
    private static Image rockSprite;

    static {
        try {
            rockSprite = ImageIO.read(new File("rock.png"));
        } catch (IOException e) {
            System.out.println("Could not find rock.png!");
        }
    }

    public Obstacle(double startX, double startY) {
        super(startX, startY, 50, 50);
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

        if (rockSprite != null) {
            g.drawImage(rockSprite, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.setColor(Color.RED);
            g.fillRect(drawX, drawY, drawWidth, drawHeight);
        }
    }

    @Override
    public Rectangle getHitbox() {
        return new Rectangle((int) getX(), (int) getY(), (int) getWidth(), (int) getHeight());
    }
}