package com.eactive.eai.data.entity.onl.authserver;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@SuppressWarnings("serial")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@Entity
@Table(name = "tseaiau11")
@org.hibernate.annotations.Table(appliesTo = "tseaiau11", comment = "oAuth2 토큰발급이력")
public class TokenIssuanceHistoryEntity extends AbstractEntity<Integer> {
	@Id
	@TableGenerator(name = "TokenIssuanceHistoryEntity", table = "TSEAISQ01", initialValue = 1, allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "TokenIssuanceHistoryEntity")
	@Column(name = "id", nullable = false)
	@Comment("자동증가 ID")
	private Integer id;

	@Column(length = 256)
	@Comment("client id")
	private String clientid;

	@Column(length = 40)
	@Comment("client명")
	private String clientname;

	@Column(length = 256)
	@Comment("권한타입")
	private String granttype;

	@Column(length = 1024)
	@Comment("scope")
	private String scope;

	@Column(length = 11)
	@Comment("Access Token 유효 기간(초)")
	private String accesstokenvalidityseconds;

	@Column(length = 256)
	@Comment("요청 IP")
	private String ipaddr;

	@Column(length = 10)
	@Comment("Http 응답 코드")
	private String httpstatus;

	@Comment("토큰 발급 일시")
	private LocalDateTime issuedat;

	@Override
	public @NonNull Integer getId() {
		return id;
	}
}
