package com.paigeon.db.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paigeon.db.converter.DateTimeConverter;
import com.paigeon.db.entity.event.EntityEventWrapper;
import com.paigeon.db.event.PaigeonActivityEvent;
import com.paigeon.db.service.PubSubService;
import com.paigeon.proto.ActivityProto;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Component
public class ActivityEventListener {

    private final PubSubService pubSubService;

    @Getter
    @Setter
    @Value("${pubsub.projectId:code-infra}")
    private String projectId;

    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Async
    @SneakyThrows
    @EventListener
    public void handleContextStart(PaigeonActivityEvent paigeonActivityEvent) {
        log.info("Handling paigeonActivityEvent  event : {} ",paigeonActivityEvent.getActivityId());
        ActivityProto. ActivityMessage.Builder activityBuilder = ActivityProto.ActivityMessage.newBuilder();
        Optional.ofNullable(paigeonActivityEvent.getActivityId()).ifPresent(activityId->activityBuilder.setActivityId(activityId.toString()));
        Optional.ofNullable(paigeonActivityEvent.getEventTimestamp()).ifPresent(eventTime->activityBuilder.setEventTimestamp(DateTimeConverter.toBigQueryDatetimeFormat(eventTime)));
        Optional.ofNullable(paigeonActivityEvent.getCategory()).ifPresent(activityBuilder::setActivityCategory);
        Optional.ofNullable(paigeonActivityEvent.getEntityId()).ifPresent(entityId->activityBuilder.setEntityId(entityId.toString()));
        Optional.ofNullable(paigeonActivityEvent.getName()).ifPresent(activityBuilder::setActivityName);
        Optional.ofNullable(paigeonActivityEvent.getPriority()).ifPresent(activityBuilder::setActivityPriority);
        Optional.ofNullable(paigeonActivityEvent.getMetadata()).ifPresent(metadata-> {
            try {
                activityBuilder.setMetadata(objectMapper.writeValueAsString(metadata));
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        });
        Optional.ofNullable(paigeonActivityEvent.getEntityType()).ifPresent(activityBuilder::setEntityType);
        Optional.ofNullable(paigeonActivityEvent.getModifiedBy()).ifPresent(activityBuilder::setModifiedBy);
        Optional.ofNullable(paigeonActivityEvent.getCreatedBy()).ifPresent(activityBuilder::setCreatedBy);
        Optional.ofNullable(paigeonActivityEvent.getTemplateId()).ifPresent(activityBuilder::setActivityTemplateId);
        Optional.ofNullable(paigeonActivityEvent.getUserId()).ifPresent(activityBuilder::setUserId);
        Optional.ofNullable(paigeonActivityEvent.getCreatedAt()).ifPresent(date->activityBuilder.setCreatedAt(DateTimeConverter.toBigQueryDatetimeFormat(date)));
        Optional.ofNullable(paigeonActivityEvent.getModifiedAt()).ifPresent(date->activityBuilder.setModifiedAt(DateTimeConverter.toBigQueryDatetimeFormat(date)));

        ActivityProto.ActivityMessage activityMessage = activityBuilder.build();
        Map<String, String> headerAttr = Map.of("entityId", paigeonActivityEvent.getEntityId().toString(),
                "entityType", paigeonActivityEvent.getEntityType());
        pubSubService.publishMessage(projectId,"activity-topic",activityMessage, headerAttr);
        log.info("Published paigeonActivityEvent  event : {}", paigeonActivityEvent.getActivityId());
    }

    @TransactionalEventListener(
//            phase = TransactionPhase.AFTER_COMMIT
//            , condition = "#event.transactional"
    )
    public void handleTransactionSaveEvent(EntityEventWrapper entity){
        log.info("transaction committed for entity : {}",entity.getEntity().getClass());
    }

}