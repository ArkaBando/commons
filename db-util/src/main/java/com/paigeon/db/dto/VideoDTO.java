package com.paigeon.db.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.springframework.data.cassandra.core.mapping.Column;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VideoDTO {
    private UUID id;
    private String title;
    private String description;
    private String handleName;
    private String size;
    private String status;
    private String url;
    private String userId;
    private String thumbnail;
    private Instant timeCreated;
    private Instant timeUpdated;
    private String category;
    private String transcoder;
    private String videoRefId;
    private String videoLibraryId;
    private int viewCount;
    private String userDisplayBaseImageUri;
    private String audience;
    Map<String, Object> captions;
    private String keywords;
    private String tags;
    private String visibility;
    private int commentCount;
}
