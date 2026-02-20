package com.eactive.eai.data.entity.onl.authserver;

import java.io.Serializable;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.LastModifiedBy;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaiau01")
@org.hibernate.annotations.Table(appliesTo = "tseaiau01", comment = "oAuth Client 정보")
public class ClientEntity extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(length = 255)
	private String id;

	@Column(unique = true, nullable = false, length = 256)
	@Comment("client id")
	private String clientid;

	@Comment("clientId 발급일시")
	private Instant clientidissuedat;

	@Column(length = 512)
	@Comment("Client 비밀번호")
	private String clientsecret;

	@Comment("client secret 만료일시")
	private Instant clientsecretexpiresat;

	@Column(length = 40)
	@Comment("client명")
	private String clientname;

	@Column(length = 1000)
	private String clientauthenticationmethods;

	@Column(length = 1000)
	@Comment("권한타입")
	private String authorizationgranttypes;

	@Column(length = 1000)
	@Comment("Redirect URI")
	private String redirecturis;

	@Column(length = 1000)
	private String postlogoutredirecturis;

	@Column(length = 1000)
	private String scopes;

	@Column(length = 2000)
	@Comment("Client 설정 정보")
	private String clientsettings;

	@Column(length = 2000)
	@Comment("토큰 설정 정보")
	private String tokensettings;

	@Column(length = 4000)
	private String cryptokey;

	@Column(length = 256)
	@Comment("허용된 IP")
	private String allowedips;

	@Column(length = 8)
	@Comment("수정인")
	@LastModifiedBy
	private String modifiedby;

	@Comment("수정일")
	private Instant modifiedat;
	
	@Column(length = 12)
	@Comment("대외기관번호")
	private String osidinstino; // for woori-ofep
	
	@Column(length = 4)
	@Comment("EAI 업무구분코드")
	private String eaibzwkdstcd; // for woori-ofep

	@Override
	public @NonNull String getId() {
		return id;
	}
}
