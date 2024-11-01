package com.paigeon.db.service;

import com.paigeon.db.entity.event.EntityEventWrapper;
import com.paigeon.db.event.PaigeonActivityEvent;

public interface EventPublisher {
    void publishEvent(EntityEventWrapper event);

    void publishEvent(PaigeonActivityEvent event);
}
