package com.paigeon.db.event;

import lombok.*;
import org.springframework.context.ApplicationEvent;

import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class PaigeonActivityEvent extends ApplicationEvent {
    private UUID entityId;
    private UUID activityId;
    private Map<String,Object> metadata;
    private ZonedDateTime eventTimestamp;
    private ZonedDateTime createdAt;
    private ZonedDateTime modifiedAt;
    private String createdBy;
    private String modifiedBy;
    private String templateId;
    private String name;
    private String category;
    private String priority;
    private String entityType;
    private String userId;

    @Builder
    public PaigeonActivityEvent(Object source, UUID entityId, Map<String,Object> metadata, ZonedDateTime eventTimestamp,
                                ZonedDateTime createdAt, ZonedDateTime modifiedAt, String createdBy, String modifiedBy,String userId,
                                String templateId, String name, String category, String priority, UUID activityId,String entityType) {
        super(source);
        this.entityId = entityId;
        this.activityId = activityId;
        this.entityType = entityType;
        this.metadata = metadata;
        this.eventTimestamp = eventTimestamp;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
        this.userId = userId;
        this.templateId = templateId;
        this.name = name;
        this.category = category;
        this.priority = priority;
        this.createdBy = createdBy;
        this.modifiedBy = modifiedBy;
    }
}