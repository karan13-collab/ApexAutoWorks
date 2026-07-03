package com.apex.events;

import com.apex.entities.Vehicle;

public class FuelEmptyEvent implements Event {
    private Vehicle vehicle;

    public FuelEmptyEvent(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }
}