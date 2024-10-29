package com.paigeon.db.service;

import lombok.SneakyThrows;

import java.util.Map;

public interface PubSubService {
    void publishMessage(String projectId, String topicName, String message);

    @SneakyThrows
    void publishMessage(String projectId, String topicId, String message, Map<String, String> headerAttributes);
}
