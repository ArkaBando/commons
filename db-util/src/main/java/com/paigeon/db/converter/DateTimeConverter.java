package com.paigeon.db.converter;

import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeConverter {

    public static final String BIG_QUERY_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss.SSSSSS";

    public static String toBigQueryDatetimeFormat(ZonedDateTime zonedDateTime) {
        if(ObjectUtils.isEmpty(zonedDateTime))
            return null;
        // Convert ZonedDateTime to LocalDateTime (stripping timezone)
        LocalDateTime localDateTime = zonedDateTime.toLocalDateTime();
        
        // Define BigQuery DATETIME format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(BIG_QUERY_DATE_TIME_FORMAT);
        
        // Format LocalDateTime to BigQuery DATETIME format
        return localDateTime.format(formatter);
    }

}