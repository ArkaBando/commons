# README #

This README would normally document whatever steps are necessary to get your application up and running.

### What is this repository for? ###

* Quick summary
* Version
* [Learn Markdown](https://bitbucket.org/tutorials/markdowndemo)

### How do I get set up? ###

* Summary of set up
* Configuration
* Dependencies
* Database configuration
* How to run tests
* Deployment instructions

### Contribution guidelines ###

* Writing tests
* Code review
* Other guidelines

### Who do I talk to? ###

* Repo owner or admin
* Other community or team contact

####Pub Sub Example

Publisher :

    package com.paigeon.db;
    
    import com.google.cloud.pubsub.v1.Publisher;
    import com.google.protobuf.ByteString;
    import com.google.pubsub.v1.ProjectTopicName;
    import com.google.pubsub.v1.PubsubMessage;
    import com.paigeon.proto.AddressProtos;
    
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



Subscriber  :

```java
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
```

### ProtoBuf cmd to gen java ###

https://cloud.google.com/bigquery/docs/write-api#data_type_conversions

* protoc --java_out=./src/main/java/ -I=src/main/proto src/main/proto/address.proto