package com.apex.entities.components;

public class EngineFactory {
    public static Engine createEngine(String engineType) {
        switch (engineType) {
            case "EcoEngine":
                return new EcoEngine();
            case "SportsEngine":
                return new SportsEngine();
            case "V8Engine":
            default:
                return new V8Engine();
        }
    }
}