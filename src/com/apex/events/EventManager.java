package com.apex.events;

import java.util.ArrayList;
import java.util.List;

public class EventManager {

    private static EventManager instance;
    private List<EventListener> listeners;

    private EventManager() {
        listeners = new ArrayList<>();
    }

    public static EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }

    public void subscribe(EventListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    public void dispatch(Event event) {
        for (EventListener listener : listeners) {
            listener.onEvent(event);
        }
    }
    public void dispatch(CollisionEvent event) {
        System.out.println("[EventManager] CollisionEvent: "
                + event.getEntityA().getClass().getSimpleName()
                + " hit "
                + event.getEntityB().getClass().getSimpleName());
        dispatch((Event) event);
    }
    public void dispatch(SpinOutEvent event) {
        System.out.println("[EventManager] SpinOutEvent: vehicle at ("
                + (int) event.getAffectedVehicle().getX()
                + ", "
                + (int) event.getAffectedVehicle().getY()
                + ")");
        dispatch((Event) event);
    }
}