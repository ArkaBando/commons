package com.paigeon.db.listener;

import com.datastax.oss.driver.api.core.CqlIdentifier;
import com.paigeon.db.cassandra.event.CustomAfterDeleteEvent;
import com.paigeon.db.entity.BaseEventListener;
import com.paigeon.db.enums.Operation;
import com.paigeon.db.service.PubSubService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.cassandra.core.mapping.event.AfterSaveEvent;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TestDBEntityListener {

    @Mock
    private PubSubService pubSubService;

    @InjectMocks
    private DBEntityListener entityListener;

    @Spy
    private  BaseEventListener baseEventListener;

//    @BeforeEach
//    public void init(){
//        entityListener.setProjectId("projectId");
//        baseEventListener = new BaseEventListener() {
//            @Override
//            public Operation[] getSupportedOperation() {
//                return BaseEventListener.super.getSupportedOperation();
//            }
//
//            @Override
//            public Boolean isTransactional() {
//                return BaseEventListener.super.isTransactional();
//            }
//        };
//    }
//
//    @Test
//    public void checkWhetherDataIsBeingPublishedToPubSubWhenSavedEventTrigger(){
//        doNothing().when(pubSubService).publishMessage(any(String.class),any(String.class),any(String.class));
//        entityListener.postSave(baseEventListener);
//        verify(pubSubService,times(1)).publishMessage(any(String.class),any(String.class),any(String.class));
//    }
//
//    @Test
//    public void checkWhetherDataIsBeingPublishedToPubSubWhenRemovedEventTrigger(){
//        doNothing().when(pubSubService).publishMessage(any(String.class),any(String.class),any(String.class));
//        entityListener.postRemove(baseEventListener);
//        verify(pubSubService,times(1)).publishMessage(any(String.class),any(String.class),any(String.class));
//    }
//
//    @Test
//    public void checkWhetherDataIsBeingPublishedToPubSubWhenSavedEventTriggerForCassandra(){
//        doNothing().when(pubSubService).publishMessage(any(String.class),any(String.class),any(String.class));
//        entityListener.onAfterSave(new AfterSaveEvent<BaseEventListener>(baseEventListener, CqlIdentifier.fromInternal("example")){
//        });
//        verify(pubSubService,times(1)).publishMessage(any(String.class),any(String.class),any(String.class));
//    }
//
//    @Test
//    public void checkWhetherDataIsBeingPublishedToPubSubWhenRemovedTriggerForCassandra(){
//        doNothing().when(pubSubService).publishMessage(any(String.class),any(String.class),any(String.class));
//        entityListener.onApplicationEvent(new CustomAfterDeleteEvent<>(baseEventListener, CqlIdentifier.fromInternal("example")){
//        });
//        verify(pubSubService,times(1)).publishMessage(any(String.class),any(String.class),any(String.class));
//    }
//
//    @Test
//    public void checkWhetherDataIsNotBeingPublishedToPubSubWhenSavedEventTriggerForNoOperationPrivilege(){
//        baseEventListener = new BaseEventListener() {
//            @Override
//            public Operation[] getSupportedOperation() {
//                return new Operation[]{};
//            }
//
//            @Override
//            public Boolean isTransactional() {
//                return BaseEventListener.super.isTransactional();
//            }
//        };
//        entityListener.postSave(baseEventListener);
//        verify(pubSubService,times(0)).publishMessage(any(String.class),any(String.class),any(String.class));
//    }
//
//    @Test
//    public void checkWhetherDataIsNotBeingPublishedToPubSubWhenDeleteEventTriggerForNoOperationPrivilege(){
//        baseEventListener = new BaseEventListener() {
//            @Override
//            public Operation[] getSupportedOperation() {
//                return new Operation[]{};
//            }
//
//            @Override
//            public Boolean isTransactional() {
//                return BaseEventListener.super.isTransactional();
//            }
//        };
//        entityListener.postRemove(baseEventListener);
//        verify(pubSubService,times(0)).publishMessage(any(String.class),any(String.class),any(String.class));
//    }

}
