package com.apex.events;

import com.apex.entities.Vehicle;

public class SpinOutEvent implements Event {
    private Vehicle affectedVehicle;

    public SpinOutEvent(Vehicle vehicle) {
        this.affectedVehicle = vehicle;
    }

    public Vehicle getAffectedVehicle() {
        return affectedVehicle;
    }
}