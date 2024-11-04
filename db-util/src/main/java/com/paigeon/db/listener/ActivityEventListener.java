package com.paigeon.db.listener;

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
        ActivityProto.ActivityMessage activityMessage = ActivityProto.ActivityMessage.newBuilder()
                .setActivityId(paigeonActivityEvent.getActivityId().toString())
                .setActivityCategory(paigeonActivityEvent.getCategory())
                .setActivityName(StringUtils.hasLength(paigeonActivityEvent.getName())?paigeonActivityEvent.getName():"")
                .setActivityTemplateId(paigeonActivityEvent.getTemplateId())
                .setCreatedAt(DateTimeConverter.toBigQueryDatetimeFormat(paigeonActivityEvent.getCreatedAt()))
                .setModifiedAt(DateTimeConverter.toBigQueryDatetimeFormat(paigeonActivityEvent.getModifiedAt()))
                .setEventTimestamp(DateTimeConverter.toBigQueryDatetimeFormat(paigeonActivityEvent.getEventTimestamp()))
                .setActivityPriority(paigeonActivityEvent.getPriority())
                .setEntityId(paigeonActivityEvent.getEntityId().toString())
                .setEntityType(paigeonActivityEvent.getEntityType())
                .setMetadata(objectMapper.writeValueAsString(paigeonActivityEvent.getMetadata()))
                .setCreatedBy(paigeonActivityEvent.getCreatedBy())
                .setModifiedBy(paigeonActivityEvent.getModifiedBy())
                .setUserId(paigeonActivityEvent.getUserId())
                .build();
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