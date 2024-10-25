package com.paigeon.db.entity;

import com.paigeon.db.enums.Operation;

public interface BaseEventListener {
    public default  Operation[] getSupportedOperation(){
        return new Operation[]{Operation.POST_PERSIST,Operation.POST_DELETE};
    }

    public default Boolean isTransactional(){
        return false;
    }
}
