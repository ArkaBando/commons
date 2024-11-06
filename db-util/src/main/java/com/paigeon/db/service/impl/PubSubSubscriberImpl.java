package com.paigeon.db.service.impl;

import com.google.api.core.ApiService;
import com.google.cloud.pubsub.v1.MessageReceiver;
import com.google.cloud.pubsub.v1.Subscriber;
import com.google.pubsub.v1.ProjectSubscriptionName;
import com.paigeon.db.service.PubSubSubscriberService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.util.concurrent.Executor;


@Slf4j
public class PubSubSubscriberImpl implements PubSubSubscriberService {

    private final String projectId;
    private final String subscriptionId;
    private final MessageReceiver receiver;
    private final Subscriber subscriber;

    public  PubSubSubscriberImpl(String projectId, String subscriptionId, MessageReceiver messageReceiverHandler, Executor executor){
        this.projectId = projectId;
        this.subscriptionId = subscriptionId;
        this.receiver = messageReceiverHandler;
        ProjectSubscriptionName subscriptionName = ProjectSubscriptionName.of(projectId, subscriptionId);
            // Create a subscriber instance
            subscriber = Subscriber.newBuilder(subscriptionName, messageReceiverHandler).build();
            subscriber.addListener(
                    new ApiService.Listener() {
                        @Override
                        public void failed(ApiService.State from, Throwable failure) {
                            log.error("Subscriber encountered an error: {}" , failure);
                        }
                    },
                    ObjectUtils.isEmpty(executor)?java.util.concurrent.Executors.newSingleThreadExecutor():executor
            );
    }

    @SneakyThrows
    @Override
    public void startSubscription(){
        try{
            ApiService service = subscriber.startAsync();
            log.info("Listening for messages... for subscriber : {} , is running : {}",subscriptionId,service.isRunning());
            // Keep the program running to receive messages
//            TimeUnit.MINUTES.sleep(10);
        } finally {

        }
    }

    @Override
    public void closeSubscriberOnShutdown(){
        if (subscriber != null) {
            subscriber.stopAsync();
        }
    }
}
