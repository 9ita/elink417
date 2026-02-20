package com.eactive.eai.data.entity.onl.inbound.error;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaicm04")
@org.hibernate.annotations.Table(appliesTo = "tseaicm04", comment = "처리불가 메시지 수신로그")
public class InboundErrorInfo extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 300)
	@Comment("EAI서비스일련번호")
	private String eaisvcserno;

	@Column(length = 50)
	@Comment("어댑터업무그룹명")
	private String adptrbzwkgroupname;

	@Column(length = 2)
	@Comment("에러구분코드")
	private String eaierrdstcd;

	@Column(length = 12)
	@Comment("에러코드")
	private String eaierrcd;
	
	@Column(length = 4000)
	@Comment("에러내용")
	private String eaierrctnt;
	
	@Column(length = 16)
	@Comment("에러발생시각")
	private String erroccurhms;
	
	@Comment("업무메시지 내용")
	@Lob
	//@Column(columnDefinition = "TEXT") // oracle 적용시 주석 처리
	private String bzwkdatactnt;

	@Column(nullable = false, length = 300)
	@Comment("EAI서버인스턴스명")
	private String eaisevrinstncname;
	
	@Column(length = 30)
	@Comment("EAI서비스코드")
	private String eaisvcname;
	
	@Column(length = 200)
	@Comment("업무서비스키명")
	private String bzwksvckeyname;

	@Override
	public @NonNull String getId() {
		return eaisvcserno;
	}
}
