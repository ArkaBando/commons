package com.paigeon.db.cassandra.event;

import com.datastax.oss.driver.api.core.CqlIdentifier;
import org.springframework.data.cassandra.core.mapping.event.CassandraMappingEvent;

public class CustomAfterDeleteEvent<T> extends CassandraMappingEvent<T> {

    public CustomAfterDeleteEvent(T source, CqlIdentifier identifier) {
        super(source,identifier);
    }

}
