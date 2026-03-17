package com.eactive.eai.rms.ext.kakaocard.watchtower;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.jackson.Jacksonized;
import org.hibernate.annotations.Comment;

import jakarta.persistence.EmbeddedId;
import java.io.Serializable;

@Builder
@Jacksonized
@Getter
@Setter
public class SubErrorLog implements Serializable {

    @Comment("어댑터 코드")
    private String adptrcd;

    @Comment("실행단계 일련번호")
    private Integer intfidseq;

    @Comment("인터페이스 ID")
    private String intfid;

    private String targetdata;

    @Comment("에러 메세지")
    private String errmsg;

    @Comment("에러 발생 일시")
    private String errregdate;

    @Comment("배치 서버 인스턴스명")
    private String eaisevrinstncname;

    @Comment("시스템 타입")
    private String systemkind;

    // id
    @Comment("마스터로그 UUID")
    private String bjobdmndmsgid;

    @Comment("송수신 구분")
    private String sndrcvkind;

    @Comment("에러로그 일련번호")
    private Integer errlogseq;

}
