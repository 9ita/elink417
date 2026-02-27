package com.eactive.eai.data.entity.onl.logger;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Lob;
import jakarta.persistence.MappedSuperclass;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@MappedSuperclass
public class EAILog extends AbstractEntity<EAILogId> implements RollingTable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private EAILogId id;

	@Column(length = 300)
	@Comment("EAI서버인스탄스명")
	private String eaisevrinstncname;

	@Column(length = 30)
	@Comment("EAI서비스명")
	private String eaisvcname;

	@Column(length = 1)
	@Comment("서비스시각유무")
	private String svchmseonot;

	@Column(length = 4)
	@Comment("서비스동기사용구분코드")
	private String svcmotivusedstcd;

	@Column(length = 10)
	@Comment("서비스처리구분명")
	private String svcprcssdsticname;

	@Column(length = 50)
	@Comment("흐름통제라우팅명")
	private String flowctrlroutname;

	@Column(length = 6)
	@Comment("통합구분명")
	private String intgradsticname;

	@Column(length = 15)
	@Comment("기동서비스구분명")
	private String gstatsvcdsticname;

	@Column(length = 2)
	@Comment("서비스처리번호")
	private String svcprcssno;

	@Column(length = 1)
	@Comment("서비스전컬럼로그여부")
	private String svcbfclmnlogyn;

	@Column(length = 1)
	@Comment("표준메시지사용여부")
	private String stndmsguseyn;

	@Column(length = 50)
	@Comment("기동시스템어댑터업무그룹명")
	private String gstatsysadptrbzwkgroupname;

	@Column(length = 60)
	@Comment("현재메시지ID명")
	private String prsntmsgidname;

	@Column(length = 12)
	@Comment("응답에러코드명")
	private String rspnserrcdname;

	@Column(length = 17)
	@Comment("메시지처리시각")
	private String msgprcssyms;

	@Column(length = 1)
	@Comment("서버로그레벨번호")
	private String sevrloglvelno;

	@Column(length = 1)
	@Comment("서비스로그레벨번호")
	private String svcloglvelno;

	@Column(length = 30)
	@Comment("오류EAI서비스명")
	private String erreaisvcname;

	@Column(length = 50)
	@Comment("요청오류변환ID명")
	private String dmnderrchngidname;

	@Column(length = 50)
	@Comment("요청에러필드명")
	private String dmnderrfldname;

	@Column(length = 50)
	@Comment("응답오류변환ID명")
	private String rspnserrchngidname;

	@Column(length = 50)
	@Comment("응답에러필드명")
	private String rspnserrfldname;

	@Column(length = 4)
	@Comment("수동인터페이스구분명")
	private String psvintfacdsticname;

	@Column(length = 5)
	@Comment("수동업무시스템명")
	private String psvbzwksysname;

	@Column(length = 12)
	@Comment("수동시스템ID명")
	private String psvsysidname;

	@Column(length = 20)
	@Comment("수동시스템서비스구분명")
	private String psvsyssvcdsticname;

	@Column(length = 50)
	@Comment("수동시스템어댑터업무그룹명")
	private String psvsysadptrbzwkgroupname;

	@Column(length = 1)
	@Comment("장애극복여부")
	private String flovryn;

	@Column(length = 1)
	@Comment("변환여부")
	private String chngyn;

	@Column(length = 50)
	@Comment("변환메시지ID명")
	private String chngmsgidname;

	@Column(length = 200)
	@Comment("입력메시지ID명")
	private String inptmsgidname;

	@Column(length = 20)
	@Comment("기본응답메시지비교내용")
	private String bascrspnsmsgcmprctnt;

	@Column(length = 1)
	@Comment("기본응답변환여부")
	private String bascrspnschngyn;

	@Column(length = 50)
	@Comment("기본응답변환메시지ID명")
	private String bascrspnschngmsgidname;

	@Column(length = 20)
	@Comment("오류응답메시지비교내용")
	private String errrspnsmsgcmprctnt;

	@Column(length = 1)
	@Comment("")
	private String errrspnschngyn;

	@Column(length = 50)
	@Comment("오류응답변환메시지ID명")
	private String errrspnschngmsgidname;

	@Column(length = 2)
	@Comment("다음서비스처리번호")
	private String nextsvcprcssno;

	@Comment("타임아웃값")
	@ColumnDefault("0")
	private Integer toutval;

	@Column(length = 1)
	@Comment("추가업무데이터여부")
	private String supplbzwkdatayn;

	@Column(length = 40)
	@Comment("키관리메시지내용")
	private String keymgtmsgctnt;

	@Column(length = 50)
	@Comment("추적보조키1내용")
	private String trackasiskey1ctnt;

	@Column(length = 50)
	@Comment("추적보조키2내용")
	private String trackasiskey2ctnt;

	@Column(length = 50)
	@Comment("추적보조키3내용")
	private String trackasiskey3ctnt;

	@Column(length = 50)
	@Comment("추적보조키4내용")
	private String trackasiskey4ctnt;

	@Column(length = 3)
	@Comment("EAI서비스코드의 그룹회사코드")
	private String eaigroupcodstcd;

	@Column(length = 40)
	@Comment("PGUID")
	private String pguid;

	@Column(length = 40)
	@Comment("ORGGUID")
	private String orgguid;
	
	@Column(length = 1)
	@Comment("송수신구분")
	private String trantype;

	@Column(length = 1)
	@Comment("응답변환타입")
	private String rspnschngmsgtype;

	@Column(length = 12)
	@Comment("EAI에러코드")
	private String eaierrcd;

	@Column(length = 1000)
	@Comment("EAI에러내용")
	private String eaierrctnt;

	@Column(length = 20)
	@Comment("서버그룹명")
	private String sevrgroupname;

	@Column(length = 20)
	@Comment("업체코드")
	private String companycode;

	@Comment("전문크기")
	@ColumnDefault("0")
	private Integer splizlength;

	@Column(length = 20)
	@Comment("adapter nick name")
	private String adptrinsticode;

	@Column(length = 20)
	@Comment("거래ID")
	private String txid;

	@Column(length = 200)
	@Comment("참조ID")
	private String refkey;

	@Column(length = 5)
	@Comment("대외업무구분코드")
	private String extbizcd;

	@Comment("EAI 업무 개별부")
	@Lob
	//@Column(columnDefinition = "TEXT") // oracle 적용시 주석 처리
	private String bzwkdatactnt;

	@Column(length = 255)
	@Comment("표준전문레이아웃 명")
	private String stdlayoutname;

	@Column(length = 20)
	@Comment("보상서비스처리명")
	private String cmpensvcprcssname;

	@Column(length = 50)
	@Comment("Outbound라우팅명")
	private String outbndroutname;

	@Column(length = 128)
	@Comment("client id")
	private String clientid;

	@Column(length = 20)
	@Comment("user id")
	private String userid;

}
