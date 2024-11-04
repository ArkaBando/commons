package com.paigeon.db.service.impl;

import com.google.api.core.ApiFuture;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.protobuf.util.JsonFormat;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.PubsubMessage;
import com.paigeon.db.service.PubSubService;
import com.paigeon.proto.ActivityProto;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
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

        } finally {
            if (publisher != null) {
                // Shutdown the publisher after publishing
                publisher.shutdown();
                publisher.awaitTermination(1, TimeUnit.MINUTES);
            }
        }
    }
}
