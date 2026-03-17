package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.sql.Timestamp;


/**
 * The persistent class for the tseaiau06 database table.
 * 
 */
@Entity
@Table(name="tseaiau06")
@NamedQuery(name="Tseaiau06.findAll", query="SELECT t FROM Tseaiau06 t")
public class Tseaiau06 implements Serializable {
	private static final long serialVersionUID = 1L;

	private byte[] authentication;

	@Column(name="create_time")
	private Timestamp createTime;

	private byte[] token;

	@Column(name="token_id", length=255)
	private String tokenId;

	public Tseaiau06() {
	}

	public byte[] getAuthentication() {
		return this.authentication;
	}

	public void setAuthentication(byte[] authentication) {
		this.authentication = authentication;
	}

	public Timestamp getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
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

}