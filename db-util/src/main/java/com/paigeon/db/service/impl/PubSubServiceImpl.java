package com.paigeon.db.service.impl;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureCallback;
import com.google.api.core.ApiFutures;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.PubsubMessage;
import com.paigeon.db.service.PubSubService;
import com.paigeon.proto.ActivityProto;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Slf4j
@Service
public class PubSubServiceImpl implements PubSubService {

    @Override
    public void publishMessage(String projectId, String topicId, String message)  {
      publishMessage(projectId,topicId,message,Map.of());
    }

    @SneakyThrows
    @Override
    public void publishMessage(String projectId, String topicId, String message, Map<String, String> headerAttributes)  {

        log.info("publishing data  headerattr : {} topic : {}, message : {}",headerAttributes,topicId,message);
        // Create a topic name
        ProjectTopicName topicName = ProjectTopicName.of(projectId, topicId);

        Publisher publisher = null;
        try {
            // Create a publisher instance
            publisher = Publisher.newBuilder(topicName).build();

            // Construct the message
            ByteString data = ByteString.copyFromUtf8(message);
            PubsubMessage pubsubMessage = PubsubMessage.newBuilder().setData(data).putAllAttributes(headerAttributes).build();

            // Publish the message
          ApiFuture<String> result  = publisher.publish(pubsubMessage);
          if(result.isDone()) {
              log.info("Message published: {}", message);
          }
          if(!result.isDone()){
              log.info("Message published failed: {}", message);
          }

            logResult(result);

        } finally {
            if (publisher != null) {
                // Shutdown the publisher after publishing
                publisher.shutdown();
                publisher.awaitTermination(1, TimeUnit.MINUTES);
            }
        }
    }

    @SneakyThrows
    @Override
    public void publishMessage(String projectId, String topicId, ActivityProto.ActivityMessage message, Map<String, String> headerAttributes)  {

        log.info("publishing data  headerattr : {} topic : {}, message : {}",headerAttributes,topicId,message.toByteString());
        // Create a topic name
        ProjectTopicName topicName = ProjectTopicName.of(projectId, topicId);

        Publisher publisher = null;
        try {
            // Create a publisher instance
            publisher = Publisher.newBuilder(topicName).build();


            PubsubMessage pubsubMessage = PubsubMessage.newBuilder().setData(message.toByteString())
                    .putAllAttributes(headerAttributes)
                    .build();

            // Publish the message
            ApiFuture<String> result  = publisher.publish(pubsubMessage);
            if(result.isDone()) {
                log.info("Message published: {}", message);
            }
            if(result.isCancelled()){
                log.info("Message published failed: {} , ex : {}", message,result.get());
            }

            logResult(result);


        } finally {
            if (publisher != null) {
                // Shutdown the publisher after publishing
                publisher.shutdown();
                publisher.awaitTermination(1, TimeUnit.MINUTES);
            }
        }
    }

    @SneakyThrows
    @Override
    public void publishMessage(String projectId, String topicId, ByteString message, Map<String, String> headerAttributes)  {

        log.info("publishing data  headerattr : {} topic : {}, message : {}",headerAttributes,topicId,message);
        // Create a topic name
        ProjectTopicName topicName = ProjectTopicName.of(projectId, topicId);

        Publisher publisher = null;
        try {
            // Create a publisher instance
            publisher = Publisher.newBuilder(topicName).build();


            PubsubMessage pubsubMessage = PubsubMessage.newBuilder().setData(message)
                    .putAllAttributes(headerAttributes)
                    .build();

            // Publish the message
            ApiFuture<String> result  = publisher.publish(pubsubMessage);
            if(result.isDone()) {
                log.info("Message published: {}", message);
            }
            if(result.isCancelled()){
                log.info("Message published failed: {} , ex : {}", message,result.get());
            }

            logResult(result);


        } finally {
            if (publisher != null) {
                // Shutdown the publisher after publishing
                publisher.shutdown();
                publisher.awaitTermination(1, TimeUnit.MINUTES);
            }
        }
    }

    private static void logResult(ApiFuture<String> result) {
        // Add a callback to handle success and failure cases
        ApiFutures.addCallback(result, new ApiFutureCallback<String>() {
            @Override
            public void onSuccess(String messageId) {
                log.info("Message published with ID: {}" , messageId);
            }

            @Override
            public void onFailure(Throwable throwable) {
                log.info("Failed to publish message: {}" , throwable.getMessage());
            }
        }, Executors.newSingleThreadExecutor());
    }
}
