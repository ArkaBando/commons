package com.paigeon.db;

import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.PubsubMessage;

import java.util.concurrent.TimeUnit;

public class PubSubPublisherExample {

    public static void main(String... args) throws Exception {
        // GCP project and Pub/Sub topic name
        String projectId = "code-infra";
        String topicId = "default-topic";

        // Create a topic name
        ProjectTopicName topicName = ProjectTopicName.of(projectId, topicId);

        Publisher publisher = null;
        try {
            // Create a publisher instance
            publisher = Publisher.newBuilder(topicName).build();

            // Construct the message
            String message = "Hello, World!";
            ByteString data = ByteString.copyFromUtf8(message);
            PubsubMessage pubsubMessage = PubsubMessage.newBuilder().setData(data).build();

            // Publish the message
            publisher.publish(pubsubMessage);
            System.out.println("Message published: " + message);

        } finally {
            if (publisher != null) {
                // Shutdown the publisher after publishing
                publisher.shutdown();
                publisher.awaitTermination(1, TimeUnit.MINUTES);
            }
        }
    }
}
