package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaiad07 database table.
 * 
 */
@Embeddable
public class Tseaiad07PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=16)
	private String msgdpsthms;

	@Column(unique=true, nullable=false, length=20)
	private String adptrgstatsevrname;

	@Column(unique=true, nullable=false, length=50)
	private String adptrgroupname;

	@Column(unique=true, nullable=false, length=55)
	private String lugroupname;

	@Column(unique=true, nullable=false, length=8)
	private String luname;

	@Column(unique=true, nullable=false, length=3)
	private String logprcssserno;

	@Column(unique=true, nullable=false, length=41)
	private String eaisvcserno;

	public Tseaiad07PK() {
	}
	public String getMsgdpsthms() {
		return this.msgdpsthms;
	}
	public void setMsgdpsthms(String msgdpsthms) {
		this.msgdpsthms = msgdpsthms;
	}
	public String getAdptrgstatsevrname() {
		return this.adptrgstatsevrname;
	}
	public void setAdptrgstatsevrname(String adptrgstatsevrname) {
		this.adptrgstatsevrname = adptrgstatsevrname;
	}
	public String getAdptrgroupname() {
		return this.adptrgroupname;
	}
	public void setAdptrgroupname(String adptrgroupname) {
		this.adptrgroupname = adptrgroupname;
	}
	public String getLugroupname() {
		return this.lugroupname;
	}
	public void setLugroupname(String lugroupname) {
		this.lugroupname = lugroupname;
	}
	public String getLuname() {
		return this.luname;
	}
	public void setLuname(String luname) {
		this.luname = luname;
	}
	public String getLogprcssserno() {
		return this.logprcssserno;
	}
	public void setLogprcssserno(String logprcssserno) {
		this.logprcssserno = logprcssserno;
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
		if (!(other instanceof Tseaiad07PK)) {
			return false;
		}
		Tseaiad07PK castOther = (Tseaiad07PK)other;
		return 
			this.msgdpsthms.equals(castOther.msgdpsthms)
			&& this.adptrgstatsevrname.equals(castOther.adptrgstatsevrname)
			&& this.adptrgroupname.equals(castOther.adptrgroupname)
			&& this.lugroupname.equals(castOther.lugroupname)
			&& this.luname.equals(castOther.luname)
			&& this.logprcssserno.equals(castOther.logprcssserno)
			&& this.eaisvcserno.equals(castOther.eaisvcserno);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.msgdpsthms.hashCode();
		hash = hash * prime + this.adptrgstatsevrname.hashCode();
		hash = hash * prime + this.adptrgroupname.hashCode();
		hash = hash * prime + this.lugroupname.hashCode();
		hash = hash * prime + this.luname.hashCode();
		hash = hash * prime + this.logprcssserno.hashCode();
		hash = hash * prime + this.eaisvcserno.hashCode();
		
		return hash;
	}
}