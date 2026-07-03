package com.apex.entities;

import com.apex.physics.Collidable;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class OilSlick extends MobileEntity implements Collidable {

    private static Image oilSprite;

    static {
        try {
            oilSprite = ImageIO.read(new File("oil.png"));
        } catch (IOException e) {
            System.out.println("Could not find oil.png! Using fallback rectangle.");
        }
    }

    public OilSlick(double startX, double startY) {
        super(startX, startY, 60, 20);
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

        if (oilSprite != null) {
            g.drawImage(oilSprite, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.setColor(new Color(20, 20, 20));
            g.fillOval(drawX, drawY, drawWidth, drawHeight); // Drawing an oval makes it look like a puddle!
        }
    }

    @Override
    public Rectangle getHitbox() {
        return new Rectangle((int) this.getX(), (int) this.getY(), (int) this.getWidth(), (int) this.getHeight());
    }
}