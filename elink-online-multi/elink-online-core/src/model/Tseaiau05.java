package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.sql.Timestamp;


/**
 * The persistent class for the tseaiau05 database table.
 * 
 */
@Entity
@Table(name="tseaiau05")
@NamedQuery(name="Tseaiau05.findAll", query="SELECT t FROM Tseaiau05 t")
public class Tseaiau05 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="authentication_id", unique=true, nullable=false, length=255)
	private String authenticationId;

	private byte[] authentication;

	@Column(name="client_id", length=255)
	private String clientId;

	@Column(name="create_time")
	private Timestamp createTime;

	@Column(name="refresh_token", length=255)
	private String refreshToken;

	private byte[] token;

	@Column(name="token_id", length=255)
	private String tokenId;

	@Column(name="user_name", length=255)
	private String userName;

	public Tseaiau05() {
	}

	public String getAuthenticationId() {
		return this.authenticationId;
	}

	public void setAuthenticationId(String authenticationId) {
		this.authenticationId = authenticationId;
	}

	public byte[] getAuthentication() {
		return this.authentication;
	}

	public void setAuthentication(byte[] authentication) {
		this.authentication = authentication;
	}

	public String getClientId() {
		return this.clientId;
	}

	public void setClientId(String clientId) {
		this.clientId = clientId;
	}

	public Timestamp getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getRefreshToken() {
		return this.refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	public byte[] getToken() {
		return this.token;
	}

	public void setToken(byte[] token) {
		this.token = token;
	}

	public String getTokenId() {
		return this.tokenId;
	}

	public void setTokenId(String tokenId) {
		this.tokenId = tokenId;
	}

	public String getUserName() {
		return this.userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

}