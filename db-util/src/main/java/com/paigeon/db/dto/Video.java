package com.paigeon.db.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Video{
    public String id;
    public String title;
    public Object description;
    public String category;
    public String videoRefId;
    public int videoLibraryId;
    public int viewCount;
    public Object url;
    public Object tags;
    public Object keywords;
    public String audience;
    public Object thumbnail;
}