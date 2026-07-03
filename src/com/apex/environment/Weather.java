package com.apex.environment;

import java.awt.Color;
import java.util.Random;

public enum Weather {
    SUNNY(1.0, 1.0, new Color(34, 139, 34)),
    RAINY(0.55, 0.85, new Color(20, 80, 20)),
    SNOWY(0.25, 0.65, new Color(200, 230, 255));

    public final double grip;
    public final double speedModifier;
    public final Color grassColor;

    Weather(double grip, double speedModifier, Color grassColor) {
        this.grip = grip;
        this.speedModifier = speedModifier;
        this.grassColor = grassColor;
    }

    public static Weather getRandomWeather() {
        Weather[] weathers = values();
        return weathers[new Random().nextInt(weathers.length)];
    }
}