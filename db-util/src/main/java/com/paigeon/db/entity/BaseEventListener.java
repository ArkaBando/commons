package com.paigeon.db.entity;

import com.paigeon.db.enums.Operation;

import java.util.Map;

public interface BaseEventListener {
    public default  Operation[] getSupportedOperation(){
        return new Operation[]{Operation.POST_PERSIST,Operation.POST_DELETE};
    }

    public default Boolean isTransactional(){
        return false;
    }

    public default Map<String,String> getAttributes(){
        return Map.of();
    }

    public default String getTopic(){
        return "default-topic";
    }
}
