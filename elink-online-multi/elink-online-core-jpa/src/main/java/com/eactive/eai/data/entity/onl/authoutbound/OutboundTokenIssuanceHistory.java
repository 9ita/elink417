package com.eactive.eai.data.entity.onl.authoutbound;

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
@Table(name = "outbound_token_issuance_hist")
@org.hibernate.annotations.Table(appliesTo = "outbound_token_issuance_hist", comment = "outbound 토큰발급이력")
public class OutboundTokenIssuanceHistory extends AbstractEntity<Integer> {
	@Id
	@TableGenerator(name = "OutboundTokenIssuanceHistory", table = "TSEAISQ01", initialValue = 1, allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "OutboundTokenIssuanceHistory")
	@Column(name = "id", nullable = false)
	@Comment("자동증가 ID")
	private Integer id;

	@Column(name = "adapter_group_name", length = 255, nullable = false)
	@Comment("대상 어댑터 그룹 명")
	private String adapterGroupName;

	@Column(name = "client_id", length = 255, nullable = false)
	@Comment("클라이언트 ID")
	private String clientId;

	@Column(name = "grant_type", length = 255)
	@Comment("인증 방식")
	private String grantType;

	@Column(name = "request_scope", length = 1000)
	@Comment("요청 Scope")
	private String requestScope;

	@Column(name = "token_sync_type", length = 20)
	@Comment("토큰 공유 타입. (local:Local Cache, cluster:Cluster Cache, db:DB)")
	private String tokenSyncType;

	@Column(name = "inst_name", length = 300)
	@Comment("요청 instance 명")
	private String instName;

	@Column(name = "requested_by", length = 8)
	@Comment("요청자")
	private String requestedBy;

	@Column(name = "access_token", length = 2000)
	@Comment("Access 토큰")
	private String accessToken;

	@Column(name = "token_type", length = 50)
	@Comment("토큰타입")
	private String tokenType;

	@Column(name = "expiration", length = 11)
	@Comment("만료시간")
	private String expiration;

	@Column(name = "scope", length = 1000)
	@Comment("허용 Scope")
	private String scope;

	@Column(name = "http_status", length = 10)
	@Comment("Http 응답 코드")
	private String httpStatus;

	@Column(name = "error_message")
	@Comment("에러 메시지")
	private String errorMessage;

	@Column(name = "issued_at")
	@Comment("토큰 발급 일시")
	private LocalDateTime issuedAt;

	@Override
	public @NonNull Integer getId() {
		return id;
	}
}