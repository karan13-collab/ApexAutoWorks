package com.apex.entities;

import com.apex.physics.Collidable;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

public class ImmunityPowerup extends MobileEntity implements Collidable {

    private double pulseTimer = 0;

    public ImmunityPowerup(double startX, double startY) {
        super(startX, startY, 32, 32);
    }

    @Override
    public void update(double deltaTime) {
        this.setY(this.getY() + (this.getVelocityY() * deltaTime));
        pulseTimer += deltaTime;
        if (this.getY() > 600) {
            this.destroy();
        }
    }

    @Override
    public void render(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = (int) this.getX() + getWidth() / 2;
        int cy = (int) this.getY() + getHeight() / 2;
        int r  = getWidth() / 2;

        float pulse = 0.35f + 0.2f * (float) Math.sin(pulseTimer * 5.0);
        g.setColor(new Color(0, 200, 255));
        g.setStroke(new BasicStroke(4));
        g.drawOval(cx - r - 7, cy - r - 7, (r + 7) * 2, (r + 7) * 2);
        g.setStroke(new BasicStroke(1));

        g.setColor(new Color(0, 170, 230));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);

        g.setColor(Color.WHITE);
        int hw = r - 5;
        int hh = r - 2;
        int[] xs = { cx,      cx + hw, cx + hw, cx,       cx - hw, cx - hw };
        int[] ys = { cy - hh, cy - hh/2, cy + hh/3, cy + hh, cy + hh/3, cy - hh/2 };
        g.fillPolygon(xs, ys, 6);

        g.setColor(new Color(0, 100, 180));
        g.setFont(new Font("Arial", Font.BOLD, r));
        g.drawString("S", cx - r / 3 + 1, cy + r / 3);
    }

    @Override
    public Rectangle getHitbox() {
        return new Rectangle((int) this.getX(), (int) this.getY(), getWidth(), getHeight());
    }
}