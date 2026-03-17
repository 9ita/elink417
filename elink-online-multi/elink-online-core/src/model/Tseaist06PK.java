package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaist06 database table.
 * 
 */
@Embeddable
public class Tseaist06PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=8)
	private String statcymd;

	@Column(unique=true, nullable=false, length=4)
	private String eaibzwkdstcd;

	@Column(unique=true, nullable=false, length=10)
	private String appdstcd;

	@Column(unique=true, nullable=false, length=20)
	private String companycode;

	@Column(unique=true, nullable=false, length=20)
	private String adptrinsticode;

	@Column(unique=true, nullable=false, length=1)
	private String typecode;

	public Tseaist06PK() {
	}
	public String getStatcymd() {
		return this.statcymd;
	}
	public void setStatcymd(String statcymd) {
		this.statcymd = statcymd;
	}
	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}
	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}
	public String getAppdstcd() {
		return this.appdstcd;
	}
	public void setAppdstcd(String appdstcd) {
		this.appdstcd = appdstcd;
	}
	public String getCompanycode() {
		return this.companycode;
	}
	public void setCompanycode(String companycode) {
		this.companycode = companycode;
	}
	public String getAdptrinsticode() {
		return this.adptrinsticode;
	}
	public void setAdptrinsticode(String adptrinsticode) {
		this.adptrinsticode = adptrinsticode;
	}
	public String getTypecode() {
		return this.typecode;
	}
	public void setTypecode(String typecode) {
		this.typecode = typecode;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaist06PK)) {
			return false;
		}
		Tseaist06PK castOther = (Tseaist06PK)other;
		return 
			this.statcymd.equals(castOther.statcymd)
			&& this.eaibzwkdstcd.equals(castOther.eaibzwkdstcd)
			&& this.appdstcd.equals(castOther.appdstcd)
			&& this.companycode.equals(castOther.companycode)
			&& this.adptrinsticode.equals(castOther.adptrinsticode)
			&& this.typecode.equals(castOther.typecode);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.statcymd.hashCode();
		hash = hash * prime + this.eaibzwkdstcd.hashCode();
		hash = hash * prime + this.appdstcd.hashCode();
		hash = hash * prime + this.companycode.hashCode();
		hash = hash * prime + this.adptrinsticode.hashCode();
		hash = hash * prime + this.typecode.hashCode();
		
		return hash;
	}
}