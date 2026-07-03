package com.apex.entities.components;

public abstract class Engine {
    private String name;
    private double horsepower;
    private double fuelEfficiency;

    public Engine(String name, double horsepower, double fuelEfficiency) {
        this.name = name;
        this.horsepower = horsepower;
        this.fuelEfficiency = fuelEfficiency;
    }

    public String getName() { return name; }
    public double getHorsepower() { return horsepower; }
    public double getFuelEfficiency() { return fuelEfficiency; }
}