package com.paigeon.db.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paigeon.db.cassandra.event.CustomAfterDeleteEvent;
import com.paigeon.db.converter.DateTimeConverter;
import com.paigeon.db.dto.VideoDTO;
import com.paigeon.db.entity.BaseEventListener;
import com.paigeon.db.enums.Operation;
import com.paigeon.db.service.PubSubService;
import com.paigeon.proto.VideoProto;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.cassandra.core.mapping.event.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Optional;

@Slf4j
@Component
@NoArgsConstructor
public class DBEntityListener extends AbstractCassandraEventListener<BaseEventListener> {

    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    public static final String VIDEO_ENTITY = "com.paigeon.media.component.video.entity.Video";

    @Getter
    @Setter
    @Autowired
    private PubSubService pubSubService;

    @Getter
    @Setter
    @Value("${pubsub.projectId:code-infra}")
    private String projectId;

    @PostPersist
    @PostUpdate
    public void postSave(BaseEventListener entity){
        if(entity.isTransactional())
            return;
        onSave(entity);
        log.info("post saved entity : {}",entity.getClass());
    }

    @PostRemove
    public void postRemove(BaseEventListener entity){
        if(entity.isTransactional())
            return;
        onDelete(entity);
        log.info("post removed entity : {}",entity.getClass());
    }

    @Override
    public void onApplicationEvent(CassandraMappingEvent<?> event) {
        super.onApplicationEvent(event);
        if(event instanceof CustomAfterDeleteEvent) {
               BaseEventListener listener = (BaseEventListener) event.getSource();
                this.onDelete(listener);
                log.info(" delete listener : {}", listener);
        }
    }

    @Override
    public void onAfterSave(AfterSaveEvent<BaseEventListener> event) {
        BaseEventListener source = event.getSource();
        onSave(source);
    }

    @Async
    private void onSave(BaseEventListener source) {
        if(Arrays.asList(source
                .getSupportedOperation())
                .contains(Operation.POST_PERSIST)) {
            try {
                if(source.getClass().getName().equalsIgnoreCase(VIDEO_ENTITY)){
                    transformToVideoProtoAndPublish(source);
                    return;
                }

                pubSubService.publishMessage(projectId, source.getTopic(), objectMapper.writeValueAsString(source),source.getAttributes());
            } catch (JsonProcessingException e) {
                log.error("error : {}", e.getMessage());
                throw new RuntimeException(e);
            }
            log.info("post scylladb saved entity : {}", source.getClass());
        } else {
            log.info("post scylladb saved entity  ops :{} not supported: {}", Operation.POST_PERSIST, source.getClass());
        }
    }

    private void transformToVideoProtoAndPublish(BaseEventListener source) throws JsonProcessingException {
        String value = objectMapper.writeValueAsString(source);
        VideoDTO videoDTO = objectMapper.readValue(value, VideoDTO.class);
        VideoProto.VideoMessage.Builder videoMessageBuilder = VideoProto.VideoMessage.newBuilder();
        Optional.ofNullable(videoDTO.getId()).ifPresent(id->videoMessageBuilder.setId(id.toString()));
        Optional.ofNullable(videoDTO.getCategory()).ifPresent(videoMessageBuilder::setCategory);
        Optional.ofNullable(videoDTO.getSize()).ifPresent(videoMessageBuilder::setSize);
        Optional.ofNullable(videoDTO.getDescription()).ifPresent(videoMessageBuilder::setDescription);
        Optional.ofNullable(videoDTO.getCaptions()).map(captions-> {
            try {
                return objectMapper.writeValueAsString(captions);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }).ifPresent(videoMessageBuilder::setCaptions);
        Optional.ofNullable(videoDTO.getAudience()).ifPresent(videoMessageBuilder::setAudience);
        Optional.ofNullable(videoDTO.getKeywords()).ifPresent(videoMessageBuilder::setKeywords);
        Optional.ofNullable(videoDTO.getStatus()).ifPresent(videoMessageBuilder::setStatus);
        Optional.ofNullable(videoDTO.getTags()).ifPresent(videoMessageBuilder::setTags);
        Optional.ofNullable(videoDTO.getThumbnail()).ifPresent(videoMessageBuilder::setThumbnail);
        Optional.ofNullable(videoDTO.getUrl()).ifPresent(videoMessageBuilder::setUrl);
        Optional.ofNullable(videoDTO.getTitle()).ifPresent(videoMessageBuilder::setTitle);
        Optional.ofNullable(videoDTO.getUserId()).ifPresent(videoMessageBuilder::setUserId);
        Optional.ofNullable(videoDTO.getUserDisplayBaseImageUri()).ifPresent(videoMessageBuilder::setUserDisplayBaseImageUri);
        Optional.ofNullable(videoDTO.getVisibility()).ifPresent(videoMessageBuilder::setVisibility);
        Optional.ofNullable(videoDTO.getVideoRefId()).ifPresent(videoMessageBuilder::setVideoRefId);
        Optional.ofNullable(videoDTO.getVideoLibraryId()).ifPresent(videoMessageBuilder::setVideoLibraryId);
        Optional.of(videoDTO.getViewCount()).ifPresent(videoMessageBuilder::setViewcount);
        Optional.ofNullable(videoDTO.getTranscoder()).ifPresent(videoMessageBuilder::setTranscoder);
        Optional.ofNullable(videoDTO.getTimeUpdated())
                .map(time-> DateTimeConverter.toBigQueryDatetimeFormat(ZonedDateTime.ofInstant(time, ZoneId.of("UTC"))))
                .ifPresent(videoMessageBuilder::setTimeUpdated);
        Optional.ofNullable(videoDTO.getTimeCreated())
                   .map(time-> DateTimeConverter.toBigQueryDatetimeFormat(ZonedDateTime.ofInstant(time, ZoneId.of("UTC"))))
                   .ifPresent(videoMessageBuilder::setTimeCreated);
        Optional.ofNullable(videoDTO.getHandleName()).ifPresent(videoMessageBuilder::setHandleName);
        Optional.of(videoDTO.getCommentCount()).ifPresent(videoMessageBuilder::setCommentscount);
        videoMessageBuilder.setLikescount(0);
        videoMessageBuilder.setDislikescount(0);
        pubSubService.publishMessage(projectId,
                source.getTopic(),
                videoMessageBuilder.build().toByteString(),
                source.getAttributes());
    }


    @Async
    public void onDelete(BaseEventListener source){
        if(Arrays.asList(source
                        .getSupportedOperation())
                .contains(Operation.POST_PERSIST)) {
            try {
                pubSubService.publishMessage(projectId, source.getTopic(), objectMapper.writeValueAsString(source),source.getAttributes());
            } catch (JsonProcessingException e) {
                log.error("error : {}", e.getMessage());
                throw new RuntimeException(e);
            }
            log.info("post scylladb deleted entity : {}", source.getClass());
        } else {
            log.info("post scylladb deleted entity  ops :{} not supported: {}", Operation.POST_PERSIST, source.getClass());
        }
    }

}
