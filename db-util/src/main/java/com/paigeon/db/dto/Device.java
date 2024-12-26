package com.paigeon.db.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Device{
    public String ipAddress;
    public String deviceType;
    public String osVersion;
    public String browser;
    public String appVersion;
    public String model;
}





