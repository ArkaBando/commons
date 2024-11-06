package com.paigeon.db.service;

import com.google.protobuf.ByteString;
import com.paigeon.proto.ActivityProto;
import lombok.SneakyThrows;

import java.util.Map;

public interface PubSubService {
    void publishMessage(String projectId, String topicName, String message);

    @SneakyThrows
    void publishMessage(String projectId, String topicId, String message, Map<String, String> headerAttributes);

    @SneakyThrows
    void publishMessage(String projectId, String topicId, ActivityProto.ActivityMessage message, Map<String, String> headerAttributes);

    @SneakyThrows
    void publishMessage(String projectId, String topicId, ByteString message, Map<String, String> headerAttributes);
}
