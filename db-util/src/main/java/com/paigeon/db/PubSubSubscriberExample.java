package com.paigeon.db;

import com.google.cloud.pubsub.v1.AckReplyConsumer;
import com.google.cloud.pubsub.v1.MessageReceiver;
import com.google.cloud.pubsub.v1.Subscriber;
import com.google.pubsub.v1.ProjectSubscriptionName;
import com.google.pubsub.v1.PubsubMessage;

import java.util.concurrent.TimeUnit;

public class PubSubSubscriberExample {

    public static void main(String... args) throws Exception {
        // GCP project and Pub/Sub subscription name
        String projectId = "code-infra";
        String subscriptionId = "sub1";

        ProjectSubscriptionName subscriptionName = ProjectSubscriptionName.of(projectId, subscriptionId);

        // Message receiver implementation
        MessageReceiver receiver = (PubsubMessage message, AckReplyConsumer consumer) -> {
            // Handle the message
            System.out.println("Message received: " + message.getData().toStringUtf8());
            consumer.ack(); // Acknowledge receipt
        };

        Subscriber subscriber = null;
        try {
            // Create a subscriber instance
            subscriber = Subscriber.newBuilder(subscriptionName, receiver).build();
            subscriber.startAsync().awaitRunning();
            System.out.println("Listening for messages...");

            // Keep the program running to receive messages
            TimeUnit.MINUTES.sleep(10);
        } finally {
            if (subscriber != null) {
                subscriber.stopAsync();
            }
        }
    }
}