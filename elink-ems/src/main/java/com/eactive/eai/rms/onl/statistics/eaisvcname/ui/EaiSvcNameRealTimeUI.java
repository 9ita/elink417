package com.eactive.eai.rms.onl.statistics.eaisvcname.ui;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EaiSvcNameRealTimeUI {
    /**
     * 10초단위로 표시
     */
    @JsonProperty("TENSEC")
    private String tensec;

    /**
     * 업무구분
     */
    @JsonProperty("EAISVCNAME")
    private String eaisvcname;

    /**
     * 업무구분
     */
    @JsonProperty("SOURCENAME")
    private String sourcename;

    /**
     * 업무구분
     */
    @JsonProperty("TARGETNAME")
    private String targetname;

    /**
     * 전체 수
     **/
    @JsonProperty("COUNTALL")
    private int countall;

    /**
     * 에러 수
     */
    @JsonProperty("COUNTERR")
    private int counterr;

    /**
     * 최소 처리시간
     */
    @JsonProperty("TOTMINTIME")
    private long totmintime;

    /**
     * 최대 처리시간
     */
    @JsonProperty("TOTMAXTIME")
    private long totmaxtime;

    /**
     * 평균 처리시간
     */
    @JsonProperty("TOTAVRTIME")
    private long totavrtime;

    /**
     * 타겟응답 최소시간
     */
    @JsonProperty("CRDMINTIME")
    private long crdmintime;

    /**
     * 타겟응답 최대시간
     */
    @JsonProperty("CRDMAXTIME")
    private long crdmaxtime;

    /**
     * 타겟응답 평균시간
     */
    @JsonProperty("CRDAVRTIME")
    private long crdavrtime;
}
