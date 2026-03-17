package com.eactive.eai.rms.ext.kakaocard.watchtower.man;

import com.eactive.eai.data.converter.LocalDateTimeFormatters;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class AdapterStatusSendHistoryUISearch {

    private final String serviceType;

    private final String searchChannel;
    private final String searchLevel;
    private final String searchType;
    private final String searchAdaptergroup;
    private final String searchInstance;
    private final String searchStatus;

    @JsonFormat(pattern = LocalDateTimeFormatters.FORMAT_YYYYMMDDHHMMSS_14)
    @DateTimeFormat(pattern = LocalDateTimeFormatters.FORMAT_YYYYMMDDHHMMSS_14)
    private final LocalDateTime searchStartTime;

    @JsonFormat(pattern = LocalDateTimeFormatters.FORMAT_YYYYMMDDHHMMSS_14)
    @DateTimeFormat(pattern = LocalDateTimeFormatters.FORMAT_YYYYMMDDHHMMSS_14)
    private final LocalDateTime searchEndTime;

}
