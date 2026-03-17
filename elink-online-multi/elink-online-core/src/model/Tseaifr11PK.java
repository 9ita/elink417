package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaifr11 database table.
 * 
 */
@Embeddable
public class Tseaifr11PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=4)
	private String eaibzwkdstcd;

	@Column(unique=true, nullable=false, length=17)
	private String msgdpstyms;

	@Column(unique=true, nullable=false, length=41)
	private String eaisvcserno;

	public Tseaifr11PK() {
	}
	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}
	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}
	public String getMsgdpstyms() {
		return this.msgdpstyms;
	}
	public void setMsgdpstyms(String msgdpstyms) {
		this.msgdpstyms = msgdpstyms;
	}
	public String getEaisvcserno() {
		return this.eaisvcserno;
	}
	public void setEaisvcserno(String eaisvcserno) {
		this.eaisvcserno = eaisvcserno;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaifr11PK)) {
			return false;
		}
		Tseaifr11PK castOther = (Tseaifr11PK)other;
		return 
			this.eaibzwkdstcd.equals(castOther.eaibzwkdstcd)
			&& this.msgdpstyms.equals(castOther.msgdpstyms)
			&& this.eaisvcserno.equals(castOther.eaisvcserno);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaibzwkdstcd.hashCode();
		hash = hash * prime + this.msgdpstyms.hashCode();
		hash = hash * prime + this.eaisvcserno.hashCode();
		
		return hash;
	}
}