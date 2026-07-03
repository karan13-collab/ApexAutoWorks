package com.apex.events;

import com.apex.entities.MobileEntity;

public class CollisionEvent implements Event {

    private MobileEntity entityA;
    private MobileEntity entityB;

    public CollisionEvent(MobileEntity entityA, MobileEntity entityB) {
        this.entityA = entityA;
        this.entityB = entityB;
    }

    public MobileEntity getEntityA() { return entityA; }
    public MobileEntity getEntityB() { return entityB; }
}