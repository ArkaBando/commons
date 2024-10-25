package com.paigeon.db.service;

import com.paigeon.db.entity.event.EntityEventWrapper;

public interface EventPublisher {
    void publishEvent(EntityEventWrapper event);
}
