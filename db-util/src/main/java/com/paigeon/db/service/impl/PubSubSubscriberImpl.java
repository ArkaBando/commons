package com.paigeon.db.service.impl;

import com.google.api.core.ApiService;
import com.google.cloud.pubsub.v1.MessageReceiver;
import com.google.cloud.pubsub.v1.MessageReceiverWithAckResponse;
import com.google.cloud.pubsub.v1.Subscriber;
import com.google.cloud.pubsub.v1.SubscriptionAdminClient;
import com.google.pubsub.v1.ModifyAckDeadlineRequest;
import com.google.pubsub.v1.ProjectSubscriptionName;
import com.google.pubsub.v1.Subscription;
import com.paigeon.db.service.PubSubSubscriberService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.util.concurrent.Executor;


@Slf4j
public class PubSubSubscriberImpl implements PubSubSubscriberService {

    private final String projectId;
    private final String subscriptionId;
    private final MessageReceiverWithAckResponse receiver;
    private final Subscriber subscriber;


    public  PubSubSubscriberImpl(String projectId, String subscriptionId, MessageReceiverWithAckResponse messageReceiverHandler, Executor executor){
        this.projectId = projectId;
        this.subscriptionId = subscriptionId;
        this.receiver = messageReceiverHandler;
        ProjectSubscriptionName subscriptionName = ProjectSubscriptionName.of(projectId, subscriptionId);
            // Create a subscriber instance
            subscriber = Subscriber.newBuilder(subscriptionName, messageReceiverHandler).build();
        try (SubscriptionAdminClient subscriptionAdminClient = SubscriptionAdminClient.create()) {
            Subscription subscription = subscriptionAdminClient.getSubscription(subscriptionName);
            log.info("Subscription: " + subscription.getName());
            if (subscription.hasDeadLetterPolicy()) {
                log.info("Dead Letter Topic: " + subscription.getDeadLetterPolicy().getDeadLetterTopic());
                log.info("Max Delivery Attempts: " + subscription.getDeadLetterPolicy().getMaxDeliveryAttempts());
            } else {
                log.info("No Dead Letter Policy found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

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
