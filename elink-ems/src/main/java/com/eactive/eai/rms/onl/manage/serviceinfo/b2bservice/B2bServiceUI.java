package com.eactive.eai.rms.onl.manage.serviceinfo.b2bservice;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class B2bServiceUI {

	/** ?몃?湲곌??앸퀎紐?*/
	@JsonProperty("EXTNLINSTIIDNFINAME")
	private String extnlInstiIdnfiName;

	/** ?쒕퉬?ㅼ쿂由ъ닚??*/
	@JsonProperty("SVCPRCSSNO")
	@Min(value = 0, message = "최소값은 0입니다.")
    @Max(value = 9, message = "최대값은 9입니다.")
    private Integer svcPrcssNo;

	/** ?대뙌?곌렇猷뱀꽕紐?*/
	@JsonProperty("ADPTRBZWKGROUPDESC")
	private String adptrBzwkGroupDesc;

	/** 湲곕낯?묐떟蹂?섏쑀臾?*/
	@JsonProperty("BASCRSPNSCHNGEONOT")
	private String bascRspnsChngEonot;

	/** 湲곕낯?묐떟蹂?섎찓?쒖?ID */
	@JsonProperty("BASCRSPNSCHNGMSGIDNAME")
	private String bascRspnsChngMsgIdName;

	/** 湲곕낯?묐떟硫붿떆吏鍮꾧탳媛?*/
	@JsonProperty("BASCRSPNSMSGCMPRCTNT")
	private String bascRspnsMsgCmprCtnt;

	/** 蹂?섏쑀臾?*/
	@JsonProperty("CHNGEONOT")
	private String chngEonot;

	/** 蹂?섎찓?쒖?ID */
	@JsonProperty("CHNGMSGIDNAME")
	private String chngMsgIdName;

	/** 蹂댁긽?쒕퉬?ㅼ쿂由ъ퐫??*/
	@JsonProperty("CMPENSVCPRCSSDSTICNAME")
	private String cmpenSvcPrcssDsticName;

	/** eai理쒖쥌?섏젙?쇱떆 */
	@JsonProperty("EAILASTAMNDYMS")
	private String eaiLastAmndyms;

	/** EAI?쒕쾭援щ텇肄붾뱶 */
	@JsonProperty("EAISEVRDSTCD")
	private String eaiSevrDstCd;

	/** ?ㅻ쪟?묐떟蹂?섏쑀臾?*/
	@JsonProperty("ERRRSPNSCHNGEONOT")
	private String errRspnsChngEonot;

	/** ?ㅻ쪟?묐떟蹂?섎찓?쒖?ID */
	@JsonProperty("ERRRSPNSCHNGMSGIDNAME")
	private String errRspnsChngMsgIdName;

	/** ?ㅻ쪟?묐떟硫붿떆吏鍮꾧탳媛?*/
	@JsonProperty("ERRRSPNSMSGCMPRCTNT")
	private String errRspnsMsgCmprCtnt;

	/** FailOver?щ? */
	@JsonProperty("FLOVRYN")
	private String flovrYn;

	/** ?ㅻ뜑?쒖뼱援щ텇肄붾뱶 */
	@JsonProperty("HDRCTRLDSTCD")
	private String hdrCtrlDstcd;

	/** 李멸퀬?대옒?ㅻ챸 */
	@JsonProperty("HDRREFCLSNAME")
	private String hdrRefClsName;

	/** 蹂寃쎄?由ъ긽?쒓뎄遺꾩퐫??*/
	@JsonProperty("MODFIMGTSTUSDSTCD")
	private String modfiMgtStusDstCd;

	/** ?ㅼ쓬?쒕퉬?ㅼ쿂由щ쾲??*/
	@JsonProperty("NEXTSVCPRCSSNO")
	@Min(value = 0, message = "최소값은 0입니다.")
    @Max(value = 9, message = "최대값은 9입니다.")
    private Integer nextSvcPrcssNo;

	/** Outbound?쇱슦?낅챸 */
	@JsonProperty("OUTBNDROUTNAME")
	private String outbndRoutName;

	/** ?섎룞?명꽣?섏씠?ㅼ쑀??*/
	@JsonProperty("PSVINTFACDSTICNAME")
	private String psvIntfacDsticName;

	/** ?섎룞?쒖뒪?쒖뼱?묓꽣?낅Т洹몃９紐?*/
	@JsonProperty("PSVSYSADPTRBZWKGROUPNAME")
	private String psvSysAdptrBzwkGroupName;

	/** ?섎룞?낅Т?쒖뒪?쒕챸 */
	@JsonProperty("PSVSYSBZWKDSTCD")
	private String psvSysBzwkDstcd;

	/** ?섎룞?쒖뒪?쏧D */
	@JsonProperty("PSVSYSIDNAME")
	private String psvSysIdName;

	/** ?섎룞?쒖뒪?쒖꽌鍮꾩뒪肄붾뱶 */
	@JsonProperty("PSVSYSSVCDSTICNAME")
	private String psvSysSvcDsticName;

	/** 異붽???젣?щ? */
	@JsonProperty("SUPPLDELYN")
	private String supplDelYn;

	/** ??꾩븘?껉컪 */
	@JsonProperty("TOUTVAL")
	@Min(value = 0, message = "최소값은 0입니다.")
    private Integer toutVal;

	/** ?ъ슜?щ? */
	@JsonProperty("USEYN")
	private String useYn;
	
	/**
	 * ?대뙌??蹂꾨챸 議고쉶??
	 */
	@JsonProperty("ADPTRNICKNAME")
	private String adptrNickName;
	
	/**
	 * 蹂듭젣??
	 */
	private String newExtnlInstiIdnfiName;
	private Integer newSvcPrcssNo;
	
}
