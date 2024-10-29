package com.paigeon.db.listener;

import com.datastax.oss.driver.api.core.cql.SimpleStatement;
import com.datastax.oss.driver.api.core.cql.Statement;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paigeon.db.cassandra.event.CustomAfterDeleteEvent;
import com.paigeon.db.entity.BaseEventListener;
import com.paigeon.db.entity.event.EntityEventWrapper;
import com.paigeon.db.enums.Operation;
import com.paigeon.db.service.PubSubService;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.Query;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.cassandra.core.mapping.event.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Arrays;

@Slf4j
@Component
@RequiredArgsConstructor
public class DBEntityListener extends AbstractCassandraEventListener<BaseEventListener> {

    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private final PubSubService pubSubService;

    @Getter
    @Setter
    @Value("${pubsub.projectId:code-infra}")
    private String projectId;

    @PostPersist
    @PostUpdate
    public void postSave(BaseEventListener entity){
        if(entity.isTransactional())
            return;
        onSave(entity);
        log.info("post saved entity : {}",entity.getClass());
    }

    @PostRemove
    public void postRemove(BaseEventListener entity){
        if(entity.isTransactional())
            return;
        onDelete(entity);
        log.info("post removed entity : {}",entity.getClass());
    }

    @Override
    public void onApplicationEvent(CassandraMappingEvent<?> event) {
        super.onApplicationEvent(event);
        if(event instanceof CustomAfterDeleteEvent) {
               BaseEventListener listener = (BaseEventListener) event.getSource();
                this.onDelete(listener);
                log.info(" delete listener : {}", listener);
        }
    }

    @Override
    public void onAfterSave(AfterSaveEvent<BaseEventListener> event) {
        BaseEventListener source = event.getSource();
        onSave(source);
    }

    private void onSave(BaseEventListener source) {
        if(Arrays.asList(source
                .getSupportedOperation())
                .contains(Operation.POST_PERSIST)) {
            try {
                pubSubService.publishMessage(projectId, "default-topic", objectMapper.writeValueAsString(source));
            } catch (JsonProcessingException e) {
                log.error("error : {}", e.getMessage());
                throw new RuntimeException(e);
            }
            log.info("post scylladb saved entity : {}", source.getClass());
        } else {
            log.info("post scylladb saved entity  ops :{} not supported: {}", Operation.POST_PERSIST, source.getClass());
        }
    }

//    public void onBeforeDelete(BeforeDeleteEvent<BaseEventListener> event) {
//
//        if (log.isDebugEnabled()) {
//            log.debug(String.format("onBeforeDelete(%s)", event.getSource()));
//        }
//
//    }

    public void onDelete(BaseEventListener source){
        if(Arrays.asList(source
                        .getSupportedOperation())
                .contains(Operation.POST_PERSIST)) {
            try {
                pubSubService.publishMessage(projectId, "default-topic", objectMapper.writeValueAsString(source));
            } catch (JsonProcessingException e) {
                log.error("error : {}", e.getMessage());
                throw new RuntimeException(e);
            }
            log.info("post scylladb deleted entity : {}", source.getClass());
        } else {
            log.info("post scylladb deleted entity  ops :{} not supported: {}", Operation.POST_PERSIST, source.getClass());
        }
    }

    @TransactionalEventListener(
//            phase = TransactionPhase.AFTER_COMMIT
//            , condition = "#event.transactional"
    )
    public void handleTransactionSaveEvent(EntityEventWrapper entity){
        log.info("transaction committed for entity : {}",entity.getEntity().getClass());
    }

}
