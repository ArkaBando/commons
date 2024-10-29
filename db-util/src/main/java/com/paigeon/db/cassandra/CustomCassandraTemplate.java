package com.paigeon.db.cassandra;

import com.datastax.oss.driver.api.core.CqlIdentifier;
import com.datastax.oss.driver.api.core.CqlSession;
import com.paigeon.db.cassandra.event.CustomAfterDeleteEvent;
import lombok.SneakyThrows;
import org.springframework.data.cassandra.SessionFactory;
import org.springframework.data.cassandra.core.CassandraTemplate;
import org.springframework.data.cassandra.core.convert.CassandraConverter;
import org.springframework.data.cassandra.core.cql.CqlOperations;
import org.springframework.data.cassandra.core.mapping.CassandraPersistentEntity;
import org.springframework.data.cassandra.core.mapping.event.BeforeDeleteEvent;
import org.springframework.util.ObjectUtils;

public class CustomCassandraTemplate extends CassandraTemplate {

    public CustomCassandraTemplate(CqlSession session) {
        super(session);
    }

    public CustomCassandraTemplate(CqlSession session, CassandraConverter converter) {
        super(session, converter);
    }

    public CustomCassandraTemplate(SessionFactory sessionFactory, CassandraConverter converter) {
        super(sessionFactory, converter);
    }

    public CustomCassandraTemplate(CqlOperations cqlOperations, CassandraConverter converter) {
        super(cqlOperations, converter);
    }

    @Override
    public boolean deleteById(Object id, Class<?> entityClass) {
            Object entity = super.selectOneById(id,entityClass);
            boolean isEntityPresent = !ObjectUtils.isEmpty(entity);
            boolean result = super.deleteById(id, entityClass);
            if(isEntityPresent) {
                this.maybeEmitEvent(() -> {
                    return new CustomAfterDeleteEvent<>(entity, this.getTableName(entityClass));
                });
            }
            return result;
    }


}
