package com.eactive.eai.data.entity.onl.b2bservice;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaihe03")
@org.hibernate.annotations.Table(appliesTo = "tseaihe03", comment = "기관별 아웃바운드 라우팅")
public class B2BService extends AbstractEntity<B2BServiceId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private B2BServiceId id;

	@Column(length = 200)
	@Comment("어댑터그룹설명")
	private String adptrbzwkgroupdesc;

	@Column(length = 1)
	@Comment("기본응답변환유무")
	private String bascrspnschngeonot;

	@Column(length = 50)
	@Comment("기본응답변환메시지ID")
	private String bascrspnschngmsgidname;

	@Column(length = 20)
	@Comment("기본응답메시지비교값")
	private String bascrspnsmsgcmprctnt;

	@Column(length = 1)
	@Comment("변환유무")
	private String chngeonot;

	@Column(length = 50)
	@Comment("변환메시지ID")
	private String chngmsgidname;

	@Column(length = 20)
	@Comment("보상서비스처리코드")
	private String cmpensvcprcssdsticname;

	@Column(length = 17)
	@Comment("eai최종수정일시")
	private String eailastamndyms;

	@Column(length = 1)
	@Comment("EAI서버구분코드")
	private String eaisevrdstcd;

	@Column(length = 1)
	@Comment("오류응답변환유무")
	private String errrspnschngeonot;

	@Column(length = 50)
	@Comment("오류응답변환메시지ID")
	private String errrspnschngmsgidname;

	@Column(length = 20)
	@Comment("오류응답메시지비교값")
	private String errrspnsmsgcmprctnt;

	@Comment("FailOver여부")
	@Column(length = 1)
	private String flovryn;

	@Column(length = 2)
	@Comment("헤더제어구분코드")
	private String hdrctrldstcd;

	@Column(length = 100)
	@Comment("참고클래스명")
	private String hdrrefclsname;

	@Column(length = 1)
	@Comment("변경관리상태구분코드")
	private String modfimgtstusdstcd;

	@Comment("다음서비스처리번호")
	@ColumnDefault("0")
	private Integer nextsvcprcssno;

	@Column(length = 50)
	@Comment("Outbound라우팅명")
	private String outbndroutname;

	@Column(length = 4)
	@Comment("수동인터페이스유형")
	private String psvintfacdsticname;

	@Column(length = 50)
	@Comment("수동시스템어댑터업무그룹명")
	private String psvsysadptrbzwkgroupname;

	@Column(length = 4)
	@Comment("수동업무시스템명")
	private String psvsysbzwkdstcd;

	@Column(length = 12)
	@Comment("수동시스템ID")
	private String psvsysidname;

	@Column(length = 20)
	@Comment("수동시스템서비스코드")
	private String psvsyssvcdsticname;

	@Column(length = 1)
	@Comment("추가삭제여부")
	private String suppldelyn;

	@Comment("타임아웃값")
	@ColumnDefault("0")
	private Integer toutval;

	@Column(length = 1)
	@Comment("사용여부")
	@ColumnDefault("'1'")
	private String useyn;

	@Override
	public @NonNull B2BServiceId getId() {
		return id;
	}
}
