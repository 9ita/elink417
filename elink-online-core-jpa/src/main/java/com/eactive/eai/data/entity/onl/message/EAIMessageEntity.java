package com.eactive.eai.data.entity.onl.message;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.converter.LocalDateTimeToStringConverter17;
import com.eactive.eai.data.converter.StringTrimConverter;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaihe01")
@org.hibernate.annotations.Table(appliesTo = "tseaihe01", comment = "EAI서비스정보")
public class EAIMessageEntity extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 30)
	@Comment("EAI서비스코드")
	private String eaisvcname;

	@Column(length = 20)
	@Comment("작성자")
	@LastModifiedBy
	private String author;

	@Column(length = 50)
	@Comment("오류요청변환ID명")
	private String dmnderrchngidname;

	@Column(length = 50)
	@Comment("오류요청에러필드명")
	private String dmnderrfldname;

	@Column(length = 4)
	@Comment("업무구분")
	private String eaibzwkdstcd;

	@Column(length = 3)
	@Comment("EAI그룹회사코드")
	@Convert(converter = StringTrimConverter.class)
	private String eaigroupcocd;

	@Column(length = 17)
	@Comment("eai등록일시")
	@LastModifiedDate
	@Convert(converter = LocalDateTimeToStringConverter17.class)
	private LocalDateTime eailastamndyms;

	@Column(length = 1)
	@Comment("EAI서버구분코드")
	private String eaisevrdstcd;

	@Column(length = 400)
	@Comment("EAI서비스설명")
	private String eaisvcdesc;

	@Column(length = 30)
	@Comment("오류EAI서비스코드명")
	private String erreaisvcname;

	@Column(length = 5)
	@Comment("대외업무구분")
	private String extbizcd;

	@Column(length = 50)
	@Comment("FlowControl 라우팅명")
	private String flowctrlroutname;

	@Column(length = 50)
	@Comment("기동시스템어댑터업무그룹명")
	private String gstatsysadptrbzwkgroupname;

	@Column(length = 1)
	@Comment("내외부(서버)구분코드")
	private String internalexternaldvcd;

	@Column(length = 6)
	@Comment("거래유형")
	private String intgradsticname;

	@Column(length = 1)
	@Comment("변경관리상태구분코드")
	private String modfimgtstusdstcd;

	@Column(length = 200)
	@Comment("참조키")
	private String refkey;

	@Column(length = 50)
	@Comment("응답오류변환ID명")
	private String rspnserrchngidname;

	@Column(length = 50)
	@Comment("응답에러필드명")
	private String rspnserrfldname;

	@Comment("서버 로그 레벨")
	@ColumnDefault("0")
	private Integer sevrloglvelno;

	@Column(length = 1)
	@Comment("보조 로그 사용여부")
	private String svcbfclmnlogyn;

	@Column(length = 1)
	@Comment("업무운영 시간여부")
	private String svchmseonot;

	@Comment("서비스 로그 레벨")
	@ColumnDefault("0")
	private Integer svcloglvelno;

	@Column(length = 4)
	@Comment("인터페이스 사용유형 ")
	private String svcmotivusedstcd;

	@Column(length = 10)
	@Comment("서비스처리유형")
	private String svcprcesdsticname;

	@Column(length = 1)
	@Comment("거래유형(R:일반거래/S:중단거래/T:시뮬레이션거래)")
	private String trantype;

	@Column(length = 20)
	@Comment("거래ID")
	private String txid;

	@Column(length = 1)
	@Comment("사용여부")
	@ColumnDefault("'1'")
	private String useyn;

	@Column(length = 5)
	@Comment("버전정보")
	@ColumnDefault("'00000'")
	private String verinfo;

	@OneToMany(mappedBy = "eaimessage", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("eaisvcname, svcprcssno")
	@ToString.Exclude
	private List<ServiceMessageEntity> serviceMessages;

	@Override
	public @NonNull String getId() {
		return eaisvcname;
	}

}
