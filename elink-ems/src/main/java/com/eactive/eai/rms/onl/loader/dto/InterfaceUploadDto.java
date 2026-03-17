package com.eactive.eai.rms.onl.loader.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface XML 데이터를 담는 DTO
 */
@Data
public class InterfaceUploadDto {

    private String eaisvcname;
    private String eaisvcdesc;
    private String eaibzwkdstcd;
    private String author;
    private String eaisevrdstcd;
    private String modfimgtstusdstcd;
    private String useyn;
    private String verinfo;
    private String trantype;
    private LocalDateTime eailastamndyms;

    // 추가 필드들
    private String flowctrlroutname;
    private String dmnderrchngidname;
    private String rspnserrchngidname;
    private String rspnserrfldname;
    private String eaigroupcocd;
    private String svcmotivusedstcd;
    private String svchmseonot;
    private String svcprcesdsticname;
    private String intgradsticname;
    private String svcbfclmnlogyn;
    private String gstatsysadptrbzwkgroupname;
    private Integer sevrloglvelno;
    private Integer svcloglvelno;

    private List<ServiceMessageDto> serviceMessages;

    @Data
    public static class ServiceMessageDto {
        private Integer svcprcssno;
        private String bascrspnschngeonot;
        private String bascrspnschngmsgidname;
        private String bascrspnsmsgcmprctnt;
        private String chngeonot;
        private String chngmsgidname;
        private String cmpensvcprcssdsticname;
        private String errrspnschngeonot;
        private String errrspnschngmsgidname;
        private String errrspnsmsgcmprctnt;
        private String flovryn;
        private String hdrctrldstcd;
        private String hdrrefclsname;
        private Integer nextsvcprcssno;
        private String outbndroutname;
        private String psvintfacdsticname;
        private String psvsysadptrbzwkgroupname;
        private String psvsysbzwkdstcd;
        private String psvsysidname;
        private String psvsyssvcdsticname;
        private String restoption;
        private String suppldelyn;
        private String timeoutcode;
        private Long toutval;
    }
}
