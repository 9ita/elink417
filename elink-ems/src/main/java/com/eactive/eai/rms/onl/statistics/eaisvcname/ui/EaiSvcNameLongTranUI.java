package com.eactive.eai.rms.onl.statistics.eaisvcname.ui;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EaiSvcNameLongTranUI {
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
     * 전체 시간
     **/
    @JsonProperty("ELMS")
    private long elms;

    /**
     * CBS전체시간
     */
    @JsonProperty("TGMS")
    private long tgms;

    /**
     * 당타발구분
     */
    @JsonProperty("SNREDVCD")
    private String snredvcd;

    /**
     * GUID
     */
    @JsonProperty("GUID")
    private String guid;


}
