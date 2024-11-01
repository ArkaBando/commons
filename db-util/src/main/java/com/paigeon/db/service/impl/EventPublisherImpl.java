package com.paigeon.db.service.impl;

import com.paigeon.db.entity.event.EntityEventWrapper;
import com.paigeon.db.event.PaigeonActivityEvent;
import com.paigeon.db.service.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventPublisherImpl implements EventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publishEvent(EntityEventWrapper event){
        applicationEventPublisher.publishEvent(event);
    }

    @Override
    public void publishEvent(PaigeonActivityEvent event){
        applicationEventPublisher.publishEvent(event);
    }
}
