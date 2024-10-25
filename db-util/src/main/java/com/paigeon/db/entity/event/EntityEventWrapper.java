package com.paigeon.db.entity.event;

import com.paigeon.db.entity.BaseEventListener;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;


public class EntityEventWrapper extends ApplicationEvent {

    @Getter
    private final BaseEventListener entity;

    public EntityEventWrapper(Object source, BaseEventListener entity){
        super(source);
        this.entity = entity;
    }
}
