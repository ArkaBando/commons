package com.paigeon.db.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WatchHistoryDTO {
    public String userId;
    public String handleName;
    public String id;
    public String category;
    public Device device;
    public int durationWatched;
    public String playbackQuality;
    public int timeWatchedUntil;
    public Video video;
    public String videoId;
    public ZonedDateTime watchedAt;
    public ZonedDateTime createdAt;
    public UserDetails userDetails;
    public Object channel;
    public String topic;
    public Map<String,Object> attributes;
    public boolean transactional;
    public ArrayList<String> supportedOperation;
}