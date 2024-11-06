package com.paigeon.db.service;

public interface PubSubSubscriberService {
    void startSubscription();

    void closeSubscriberOnShutdown();
}
